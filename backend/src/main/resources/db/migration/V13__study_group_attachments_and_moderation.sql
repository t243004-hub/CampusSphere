-- Study-group attachments and member reporting/moderation.
-- Private objects are readable only by active group members while the post remains visible.

ALTER TABLE public.study_group_posts
    ADD COLUMN moderation_status varchar(16) NOT NULL DEFAULT 'VISIBLE'
        CHECK (moderation_status IN ('VISIBLE', 'REMOVED')),
    ADD COLUMN moderated_by uuid REFERENCES public.student_profiles(id) ON DELETE SET NULL,
    ADD COLUMN moderated_at timestamptz,
    ADD COLUMN moderation_note varchar(1000) NOT NULL DEFAULT '';

ALTER TABLE public.study_group_comments
    ADD COLUMN moderation_status varchar(16) NOT NULL DEFAULT 'VISIBLE'
        CHECK (moderation_status IN ('VISIBLE', 'REMOVED')),
    ADD COLUMN moderated_by uuid REFERENCES public.student_profiles(id) ON DELETE SET NULL,
    ADD COLUMN moderated_at timestamptz,
    ADD COLUMN moderation_note varchar(1000) NOT NULL DEFAULT '',
    ADD CONSTRAINT uq_study_group_comments_target UNIQUE (id, post_id, group_id, batch_id);

CREATE TABLE public.study_group_attachments (
    id uuid PRIMARY KEY,
    group_id uuid NOT NULL,
    post_id uuid NOT NULL,
    batch_id uuid NOT NULL,
    uploader_id uuid NOT NULL,
    file_name varchar(255) NOT NULL,
    mime_type varchar(150) NOT NULL CHECK (mime_type IN (
        'application/pdf',
        'application/msword',
        'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
        'application/vnd.ms-powerpoint',
        'application/vnd.openxmlformats-officedocument.presentationml.presentation',
        'application/vnd.ms-excel',
        'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
        'image/png',
        'image/jpeg',
        'text/plain',
        'application/zip',
        'application/x-zip-compressed'
    )),
    size_bytes bigint NOT NULL CHECK (size_bytes > 0 AND size_bytes <= 10485760),
    storage_path text NOT NULL UNIQUE,
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT fk_study_group_attachment_post
        FOREIGN KEY (post_id, group_id, batch_id)
        REFERENCES public.study_group_posts(id, group_id, batch_id) ON DELETE CASCADE,
    CONSTRAINT fk_study_group_attachment_uploader
        FOREIGN KEY (batch_id, uploader_id)
        REFERENCES public.batch_memberships(batch_id, user_id) ON DELETE CASCADE,
    CONSTRAINT ck_study_group_attachment_name CHECK (
        length(trim(file_name)) BETWEEN 1 AND 255
        AND position('/' IN file_name) = 0
        AND position(chr(92) IN file_name) = 0
        AND position('..' IN file_name) = 0
        AND file_name ~ '^[A-Za-z0-9 _.,''!&$@=;:+?()\-]+$'
    ),
    CONSTRAINT ck_study_group_attachment_path CHECK (
        storage_path = group_id::text || '/' || post_id::text || '/'
            || uploader_id::text || '/' || id::text || '/' || file_name
    )
);

CREATE INDEX idx_study_group_attachments_post
    ON public.study_group_attachments(group_id, post_id, created_at);

ALTER TABLE public.study_group_attachments ENABLE ROW LEVEL SECURITY;

CREATE POLICY study_group_attachments_select_members
ON public.study_group_attachments FOR SELECT TO authenticated
USING (
    uploader_id = (SELECT auth.uid())
    OR (app_private.is_study_group_member(group_id)
        AND EXISTS (
            SELECT 1 FROM public.study_group_posts post
            WHERE post.id = study_group_attachments.post_id
              AND post.group_id = study_group_attachments.group_id
              AND post.moderation_status = 'VISIBLE'
        ))
    OR app_private.can_manage_study_group(group_id)
);

CREATE POLICY study_group_attachments_insert_members
ON public.study_group_attachments FOR INSERT TO authenticated
WITH CHECK (
    uploader_id = (SELECT auth.uid())
    AND app_private.is_study_group_member(group_id)
    AND EXISTS (
        SELECT 1 FROM public.study_group_posts post
        WHERE post.id = study_group_attachments.post_id
          AND post.group_id = study_group_attachments.group_id
          AND post.moderation_status = 'VISIBLE'
    )
);

CREATE POLICY study_group_attachments_delete_owner_or_manager
ON public.study_group_attachments FOR DELETE TO authenticated
USING (
    uploader_id = (SELECT auth.uid())
    OR app_private.can_manage_study_group(group_id)
);

REVOKE ALL ON TABLE public.study_group_attachments FROM PUBLIC, anon, authenticated;
GRANT SELECT, INSERT, DELETE ON TABLE public.study_group_attachments TO authenticated;

-- Only group owners/batch administrators may change moderation metadata.
CREATE OR REPLACE FUNCTION app_private.guard_study_group_moderation_fields()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $trigger$
BEGIN
    IF NEW.moderation_status IS DISTINCT FROM OLD.moderation_status
       OR NEW.moderated_by IS DISTINCT FROM OLD.moderated_by
       OR NEW.moderated_at IS DISTINCT FROM OLD.moderated_at
       OR NEW.moderation_note IS DISTINCT FROM OLD.moderation_note THEN
        IF NOT app_private.can_manage_study_group(OLD.group_id) THEN
            RAISE EXCEPTION 'Only a group moderator can change moderation metadata'
                USING ERRCODE = '42501';
        END IF;
    END IF;
    RETURN NEW;
END;
$trigger$;

REVOKE ALL ON FUNCTION app_private.guard_study_group_moderation_fields() FROM PUBLIC, anon, authenticated;

CREATE TRIGGER trg_guard_study_group_post_moderation
BEFORE UPDATE ON public.study_group_posts
FOR EACH ROW EXECUTE FUNCTION app_private.guard_study_group_moderation_fields();

CREATE TRIGGER trg_guard_study_group_comment_moderation
BEFORE UPDATE ON public.study_group_comments
FOR EACH ROW EXECUTE FUNCTION app_private.guard_study_group_moderation_fields();

CREATE POLICY study_group_comments_moderate_update
ON public.study_group_comments FOR UPDATE TO authenticated
USING (app_private.can_manage_study_group(group_id))
WITH CHECK (app_private.can_manage_study_group(group_id));

GRANT UPDATE ON public.study_group_comments TO authenticated;

CREATE TABLE public.study_group_reports (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    group_id uuid NOT NULL,
    post_id uuid NOT NULL,
    comment_id uuid,
    batch_id uuid NOT NULL,
    reporter_id uuid NOT NULL,
    reason varchar(32) NOT NULL CHECK (reason IN (
        'SPAM', 'HARASSMENT', 'INAPPROPRIATE', 'MISINFORMATION', 'OTHER'
    )),
    details varchar(1000) NOT NULL DEFAULT '',
    status varchar(16) NOT NULL DEFAULT 'OPEN'
        CHECK (status IN ('OPEN', 'RESOLVED', 'DISMISSED')),
    resolution_note varchar(1000) NOT NULL DEFAULT '',
    reviewed_by uuid REFERENCES public.student_profiles(id) ON DELETE SET NULL,
    reviewed_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT fk_study_group_report_post
        FOREIGN KEY (post_id, group_id, batch_id)
        REFERENCES public.study_group_posts(id, group_id, batch_id) ON DELETE CASCADE,
    CONSTRAINT fk_study_group_report_comment
        FOREIGN KEY (comment_id, post_id, group_id, batch_id)
        REFERENCES public.study_group_comments(id, post_id, group_id, batch_id) ON DELETE CASCADE,
    CONSTRAINT fk_study_group_reporter
        FOREIGN KEY (batch_id, reporter_id)
        REFERENCES public.batch_memberships(batch_id, user_id) ON DELETE CASCADE,
    CONSTRAINT ck_study_group_report_details CHECK (length(trim(details)) <= 1000)
);

CREATE INDEX idx_study_group_reports_open
    ON public.study_group_reports(group_id, created_at DESC)
    WHERE status = 'OPEN';

CREATE UNIQUE INDEX uq_study_group_report_open_by_reporter
    ON public.study_group_reports(
        reporter_id, post_id, COALESCE(comment_id, '00000000-0000-0000-0000-000000000000'::uuid)
    ) WHERE status = 'OPEN';

ALTER TABLE public.study_group_reports ENABLE ROW LEVEL SECURITY;

CREATE POLICY study_group_reports_select_reporter_or_manager
ON public.study_group_reports FOR SELECT TO authenticated
USING (
    reporter_id = (SELECT auth.uid())
    OR app_private.can_manage_study_group(group_id)
);

CREATE POLICY study_group_reports_insert_member
ON public.study_group_reports FOR INSERT TO authenticated
WITH CHECK (
    reporter_id = (SELECT auth.uid())
    AND app_private.is_study_group_member(group_id)
);

CREATE POLICY study_group_reports_update_manager
ON public.study_group_reports FOR UPDATE TO authenticated
USING (app_private.can_manage_study_group(group_id))
WITH CHECK (app_private.can_manage_study_group(group_id));

REVOKE ALL ON TABLE public.study_group_reports FROM PUBLIC, anon, authenticated;
GRANT SELECT, INSERT, UPDATE ON TABLE public.study_group_reports TO authenticated;

CREATE OR REPLACE FUNCTION app_private.can_access_study_group_attachment(
    p_name text,
    p_mode text
)
RETURNS boolean
LANGUAGE plpgsql
STABLE
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    folders text[];
    path_group uuid;
    path_post uuid;
    path_uploader uuid;
    path_attachment uuid;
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
        RETURN path_uploader = (SELECT auth.uid())
           AND app_private.is_study_group_member(path_group)
           AND EXISTS (
               SELECT 1 FROM public.study_group_posts post
               WHERE post.id = path_post
                 AND post.group_id = path_group
                 AND post.moderation_status = 'VISIBLE'
           );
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
$$;

REVOKE ALL ON FUNCTION app_private.can_access_study_group_attachment(text, text)
    FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION app_private.can_access_study_group_attachment(text, text)
    TO authenticated;

INSERT INTO storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
VALUES (
    'study-group-files',
    'study-group-files',
    false,
    10485760,
    ARRAY[
        'application/pdf',
        'application/msword',
        'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
        'application/vnd.ms-powerpoint',
        'application/vnd.openxmlformats-officedocument.presentationml.presentation',
        'application/vnd.ms-excel',
        'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
        'image/png',
        'image/jpeg',
        'text/plain',
        'application/zip',
        'application/x-zip-compressed'
    ]::text[]
)
ON CONFLICT (id) DO UPDATE
SET name = EXCLUDED.name,
    public = false,
    file_size_limit = EXCLUDED.file_size_limit,
    allowed_mime_types = EXCLUDED.allowed_mime_types;

DROP POLICY IF EXISTS study_group_files_read_member ON storage.objects;
CREATE POLICY study_group_files_read_member
ON storage.objects FOR SELECT TO authenticated
USING (
    bucket_id = 'study-group-files'
    AND app_private.can_access_study_group_attachment(name, 'read')
);

DROP POLICY IF EXISTS study_group_files_upload_member ON storage.objects;
CREATE POLICY study_group_files_upload_member
ON storage.objects FOR INSERT TO authenticated
WITH CHECK (
    bucket_id = 'study-group-files'
    AND app_private.can_access_study_group_attachment(name, 'upload')
);

DROP POLICY IF EXISTS study_group_files_delete_owner_or_manager ON storage.objects;
CREATE POLICY study_group_files_delete_owner_or_manager
ON storage.objects FOR DELETE TO authenticated
USING (
    bucket_id = 'study-group-files'
    AND app_private.can_access_study_group_attachment(name, 'delete')
);
