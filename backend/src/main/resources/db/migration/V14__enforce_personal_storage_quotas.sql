-- Enforce a per-student aggregate personal-file quota.
-- The advisory transaction lock serializes concurrent uploads by the same owner.
CREATE OR REPLACE FUNCTION app_private.enforce_personal_file_storage_quota()
RETURNS trigger
LANGUAGE plpgsql
SET search_path = ''
AS $quota$
DECLARE
    current_usage_bytes bigint;
    quota_bytes constant bigint := 262144000; -- 250 MiB
BEGIN
    PERFORM pg_catalog.pg_advisory_xact_lock(
        pg_catalog.hashtextextended(NEW.owner_id::text, 0::bigint)
    );

    SELECT COALESCE(SUM(file_record.size_bytes), 0)::bigint
      INTO current_usage_bytes
      FROM public.personal_files file_record
     WHERE file_record.owner_id = NEW.owner_id;

    IF current_usage_bytes + NEW.size_bytes > quota_bytes THEN
        RAISE EXCEPTION 'Personal storage quota exceeded: maximum 250 MiB per account.'
            USING ERRCODE = '23514';
    END IF;

    RETURN NEW;
END;
$quota$;

REVOKE ALL ON FUNCTION app_private.enforce_personal_file_storage_quota()
    FROM PUBLIC, anon, authenticated;

CREATE TRIGGER trg_enforce_personal_file_storage_quota
BEFORE INSERT ON public.personal_files
FOR EACH ROW
EXECUTE FUNCTION app_private.enforce_personal_file_storage_quota();


-- Enforce the same limit at the Storage API boundary, including uploads that
-- never make it to the personal_files metadata API. Storage's metadata->>'size'
-- is the uploaded object size; the advisory lock serializes concurrent uploads.
CREATE OR REPLACE FUNCTION app_private.can_upload_personal_file_object(
    p_name text,
    p_metadata jsonb
)
RETURNS boolean
LANGUAGE plpgsql
VOLATILE
SECURITY DEFINER
SET search_path = ''
AS $storage_quota$
DECLARE
    folders text[];
    path_owner uuid;
    new_size_bytes bigint;
    current_usage_bytes bigint;
    quota_bytes constant bigint := 262144000; -- 250 MiB
BEGIN
    folders := storage.foldername(p_name);
    IF folders IS NULL OR cardinality(folders) <> 2 THEN
        RETURN false;
    END IF;

    IF folders[1] !~* '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$'
       OR folders[2] !~* '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$' THEN
        RETURN false;
    END IF;

    path_owner := folders[1]::uuid;
    IF path_owner <> (SELECT auth.uid()) THEN
        RETURN false;
    END IF;

    IF p_metadata IS NULL OR COALESCE(p_metadata->>'size', '') !~ '^[0-9]+$' THEN
        RETURN false;
    END IF;

    new_size_bytes := (p_metadata->>'size')::bigint;
    IF new_size_bytes <= 0 OR new_size_bytes > 26214400 THEN
        RETURN false;
    END IF;

    PERFORM pg_catalog.pg_advisory_xact_lock(
        pg_catalog.hashtextextended(path_owner::text, 0::bigint)
    );

    SELECT COALESCE(
               SUM(CASE
                     WHEN COALESCE(object_record.metadata->>'size', '') ~ '^[0-9]+$'
                     THEN (object_record.metadata->>'size')::bigint
                     ELSE 0
                   END),
               0
           )::bigint
      INTO current_usage_bytes
      FROM storage.objects object_record
     WHERE object_record.bucket_id = 'personal-files'
       AND object_record.owner_id = path_owner::text
       AND NOT COALESCE(object_record.is_delete_marker, false);

    RETURN current_usage_bytes + new_size_bytes <= quota_bytes;
END;
$storage_quota$;

REVOKE ALL ON FUNCTION app_private.can_upload_personal_file_object(text, jsonb)
    FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION app_private.can_upload_personal_file_object(text, jsonb)
    TO authenticated;

DROP POLICY IF EXISTS personal_files_storage_upload_owner ON storage.objects;
CREATE POLICY personal_files_storage_upload_owner
ON storage.objects FOR INSERT TO authenticated
WITH CHECK (
    bucket_id = 'personal-files'
    AND app_private.can_upload_personal_file_object(name, metadata)
);


-- Return account usage from the actual private Storage objects, including
-- objects left behind if a client-side metadata cleanup fails.
CREATE OR REPLACE FUNCTION app_private.get_personal_storage_usage()
RETURNS TABLE(file_count bigint, used_bytes bigint)
LANGUAGE plpgsql
STABLE
SECURITY DEFINER
SET search_path = ''
AS $usage$
DECLARE
    current_owner uuid := (SELECT auth.uid());
BEGIN
    IF current_owner IS NULL THEN
        RAISE EXCEPTION 'Authentication is required to view personal storage usage.'
            USING ERRCODE = '42501';
    END IF;

    RETURN QUERY
    SELECT
        COUNT(DISTINCT object_record.name)::bigint,
        COALESCE(
            SUM(CASE
                  WHEN COALESCE(object_record.metadata->>'size', '') ~ '^[0-9]+$'
                  THEN (object_record.metadata->>'size')::bigint
                  ELSE 0
                END),
            0
        )::bigint
    FROM storage.objects object_record
    WHERE object_record.bucket_id = 'personal-files'
      AND object_record.owner_id = current_owner::text
      AND NOT COALESCE(object_record.is_delete_marker, false);
END;
$usage$;

REVOKE ALL ON FUNCTION app_private.get_personal_storage_usage()
    FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION app_private.get_personal_storage_usage()
    TO authenticated;
