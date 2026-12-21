-- Enforce the attachment cap at the private Storage boundary as well as
-- at the metadata API. This prevents direct Storage uploads from bypassing
-- the five-attachment-per-post limit.
CREATE OR REPLACE FUNCTION app_private.can_access_study_group_attachment(
    p_name text,
    p_mode text
)
RETURNS boolean
LANGUAGE plpgsql
VOLATILE
SECURITY DEFINER
SET search_path = ''
AS $attachment_access$
DECLARE
    folders text[];
    path_group uuid;
    path_post uuid;
    path_uploader uuid;
    path_attachment uuid;
    existing_objects bigint;
BEGIN
    folders := storage.foldername(p_name);
    IF folders IS NULL OR cardinality(folders) <> 4 THEN
        RETURN false;
    END IF;

    IF folders[1] !~* '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$'
       OR folders[2] !~* '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$'
       OR folders[3] !~* '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$'
       OR folders[4] !~* '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$' THEN
        RETURN false;
    END IF;

    path_group := folders[1]::uuid;
    path_post := folders[2]::uuid;
    path_uploader := folders[3]::uuid;
    path_attachment := folders[4]::uuid;

    IF p_mode = 'upload' THEN
        IF path_uploader <> (SELECT auth.uid())
           OR NOT app_private.is_study_group_member(path_group) THEN
            RETURN false;
        END IF;

        IF NOT EXISTS (
            SELECT 1 FROM public.study_group_posts post
            WHERE post.id = path_post
              AND post.group_id = path_group
              AND post.moderation_status = 'VISIBLE'
        ) THEN
            RETURN false;
        END IF;

        -- Serialize direct object uploads for this post. A transaction lock
        -- makes the count-and-insert decision safe across concurrent members.
        PERFORM pg_catalog.pg_advisory_xact_lock(
            pg_catalog.hashtextextended(path_group::text || '/' || path_post::text, 0::bigint)
        );

        SELECT count(*)::bigint
          INTO existing_objects
          FROM storage.objects object_record
         WHERE object_record.bucket_id = 'study-group-files'
           AND object_record.name LIKE path_group::text || '/' || path_post::text || '/%'
           AND NOT COALESCE(object_record.is_delete_marker, false);

        RETURN existing_objects < 5;

    ELSIF p_mode = 'read' THEN
        RETURN EXISTS (
            SELECT 1
            FROM public.study_group_attachments attachment
            JOIN public.study_group_posts post
              ON post.id = attachment.post_id
             AND post.group_id = attachment.group_id
             AND post.batch_id = attachment.batch_id
            WHERE attachment.id = path_attachment
              AND attachment.group_id = path_group
              AND attachment.post_id = path_post
              AND attachment.uploader_id = path_uploader
              AND attachment.storage_path = p_name
              AND post.moderation_status = 'VISIBLE'
              AND (
                  app_private.is_study_group_member(path_group)
                  OR app_private.can_manage_study_group(path_group)
              )
        );
    ELSIF p_mode = 'delete' THEN
        RETURN path_uploader = (SELECT auth.uid())
            OR app_private.can_manage_study_group(path_group);
    END IF;

    RETURN false;
END;
$attachment_access$;

REVOKE ALL ON FUNCTION app_private.can_access_study_group_attachment(text, text)
    FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION app_private.can_access_study_group_attachment(text, text)
    TO authenticated;


-- Direct authenticated INSERTs into attachment metadata must point to a real
-- private Storage object owned by the same uploader, not merely a well-formed path.
CREATE OR REPLACE FUNCTION app_private.has_study_group_attachment_object(
    p_path text,
    p_owner uuid,
    p_size_bytes bigint
)
RETURNS boolean
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = ''
AS $attachment_object$
    SELECT p_owner = (SELECT auth.uid())
       AND p_size_bytes > 0
       AND p_size_bytes <= 10485760
       AND EXISTS (
            SELECT 1
            FROM storage.objects object_record
            WHERE object_record.bucket_id = 'study-group-files'
              AND object_record.name = p_path
              AND object_record.owner_id = p_owner::text
              AND CASE
                    WHEN COALESCE(object_record.metadata->>'size', '') <> ''
                     AND COALESCE(object_record.metadata->>'size', '') !~ '[^0-9]'
                    THEN (object_record.metadata->>'size')::bigint = p_size_bytes
                    ELSE false
                  END
       );
$attachment_object$;

REVOKE ALL ON FUNCTION app_private.has_study_group_attachment_object(text, uuid, bigint)
    FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION app_private.has_study_group_attachment_object(text, uuid, bigint)
    TO authenticated;

DROP POLICY IF EXISTS study_group_attachments_insert_members
    ON public.study_group_attachments;
CREATE POLICY study_group_attachments_insert_members
ON public.study_group_attachments FOR INSERT TO authenticated
WITH CHECK (
    uploader_id = (SELECT auth.uid())
    AND app_private.is_study_group_member(group_id)
    AND app_private.has_study_group_attachment_object(storage_path, uploader_id, size_bytes)
    AND EXISTS (
        SELECT 1 FROM public.study_group_posts post
        WHERE post.id = study_group_attachments.post_id
          AND post.group_id = study_group_attachments.group_id
          AND post.moderation_status = 'VISIBLE'
    )
);
