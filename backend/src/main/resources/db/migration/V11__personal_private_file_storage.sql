-- Personal private files in Supabase Storage.
-- A user can access objects only under their own user UUID and only published
-- metadata is visible to the download policy.

CREATE TABLE public.personal_files (
    id uuid PRIMARY KEY,
    owner_id uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE CASCADE,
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
    size_bytes bigint NOT NULL CHECK (size_bytes > 0 AND size_bytes <= 26214400),
    category varchar(40) NOT NULL CHECK (category IN (
        'Personal Document', 'Lecture Notes', 'Assignment', 'Lab Report',
        'Project Resource', 'Reference', 'Other'
    )),
    description varchar(2000) NOT NULL DEFAULT '',
    storage_path text NOT NULL UNIQUE,
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uq_personal_files_owner_id UNIQUE (owner_id, id),
    CONSTRAINT ck_personal_files_name CHECK (
        length(trim(file_name)) BETWEEN 1 AND 255
        AND position('/' IN file_name) = 0
        AND position(chr(92) IN file_name) = 0
        AND position('..' IN file_name) = 0
    ),
    CONSTRAINT ck_personal_files_path CHECK (
        storage_path = owner_id::text || '/' || id::text || '/' || file_name
    )
);

CREATE INDEX idx_personal_files_owner_created
    ON public.personal_files(owner_id, created_at DESC);

ALTER TABLE public.personal_files ENABLE ROW LEVEL SECURITY;

CREATE POLICY personal_files_select_owner
ON public.personal_files FOR SELECT TO authenticated
USING (owner_id = (SELECT auth.uid()));

CREATE POLICY personal_files_insert_owner
ON public.personal_files FOR INSERT TO authenticated
WITH CHECK (owner_id = (SELECT auth.uid()));

CREATE POLICY personal_files_delete_owner
ON public.personal_files FOR DELETE TO authenticated
USING (owner_id = (SELECT auth.uid()));

REVOKE ALL ON TABLE public.personal_files FROM PUBLIC, anon, authenticated;
GRANT SELECT, INSERT, DELETE ON public.personal_files TO authenticated;

CREATE OR REPLACE FUNCTION app_private.can_access_personal_file_object(
    p_name text,
    p_allow_unpublished boolean DEFAULT false
)
RETURNS boolean
LANGUAGE plpgsql
STABLE
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    folders text[];
    path_owner uuid;
    file_id uuid;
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
    file_id := folders[2]::uuid;

    IF path_owner <> (SELECT auth.uid()) THEN
        RETURN false;
    END IF;

    IF p_allow_unpublished THEN
        RETURN true;
    END IF;

    RETURN EXISTS (
        SELECT 1
        FROM public.personal_files file_record
        WHERE file_record.owner_id = path_owner
          AND file_record.id = file_id
          AND file_record.storage_path = p_name
    );
END;
$$;

REVOKE ALL ON FUNCTION app_private.can_access_personal_file_object(text, boolean)
    FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION app_private.can_access_personal_file_object(text, boolean)
    TO authenticated;

INSERT INTO storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
VALUES (
    'personal-files',
    'personal-files',
    false,
    26214400,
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

DROP POLICY IF EXISTS personal_files_storage_read_owner ON storage.objects;
CREATE POLICY personal_files_storage_read_owner
ON storage.objects FOR SELECT TO authenticated
USING (
    bucket_id = 'personal-files'
    AND app_private.can_access_personal_file_object(name, false)
);

DROP POLICY IF EXISTS personal_files_storage_upload_owner ON storage.objects;
CREATE POLICY personal_files_storage_upload_owner
ON storage.objects FOR INSERT TO authenticated
WITH CHECK (
    bucket_id = 'personal-files'
    AND app_private.can_access_personal_file_object(name, true)
);

DROP POLICY IF EXISTS personal_files_storage_delete_owner ON storage.objects;
CREATE POLICY personal_files_storage_delete_owner
ON storage.objects FOR DELETE TO authenticated
USING (
    bucket_id = 'personal-files'
    AND app_private.can_access_personal_file_object(name, true)
);
