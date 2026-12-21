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
