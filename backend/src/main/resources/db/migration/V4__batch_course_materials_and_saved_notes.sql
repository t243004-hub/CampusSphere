-- Course-wise shared materials and private saved references in My Notes.
-- Every public table has RLS. The storage bucket is private and follows batch membership.

CREATE TABLE IF NOT EXISTS public.batch_courses (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    batch_id uuid NOT NULL REFERENCES public.batch_communities(id) ON DELETE CASCADE,
    course_code varchar(40) NOT NULL,
    course_name varchar(180) NOT NULL,
    description text NOT NULL DEFAULT '',
    created_by uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE RESTRICT,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uq_batch_courses_code UNIQUE (batch_id, course_code),
    CONSTRAINT uq_batch_courses_id_batch UNIQUE (id, batch_id)
);

CREATE TABLE IF NOT EXISTS public.batch_materials (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    batch_id uuid NOT NULL REFERENCES public.batch_communities(id) ON DELETE CASCADE,
    course_id uuid NOT NULL,
    title varchar(180) NOT NULL,
    category varchar(40) NOT NULL CHECK (category IN (
        'Lecture Notes', 'Lecture Slides', 'Previous Questions', 'Class Test Questions',
        'Lab Materials', 'Lab Reports', 'Assignments', 'Project Resources',
        'Books & References', 'Other Resources'
    )),
    description text NOT NULL DEFAULT '',
    file_name varchar(255) NOT NULL,
    mime_type varchar(150) NOT NULL CHECK (mime_type IN (
        'application/pdf',
        'application/msword',
        'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
        'application/vnd.ms-powerpoint',
        'application/vnd.openxmlformats-officedocument.presentationml.presentation',
        'application/vnd.ms-excel',
        'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
        'image/png', 'image/jpeg', 'text/plain',
        'application/zip', 'application/x-zip-compressed'
    )),
    file_size_bytes bigint NOT NULL CHECK (file_size_bytes > 0 AND file_size_bytes <= 6291456),
    storage_path text NOT NULL UNIQUE,
    uploaded_by uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE RESTRICT,
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT fk_batch_materials_course_batch
        FOREIGN KEY (course_id, batch_id)
        REFERENCES public.batch_courses(id, batch_id)
        ON DELETE RESTRICT
);

ALTER TABLE public.personal_notes
    ADD COLUMN IF NOT EXISTS source_material_id uuid
    REFERENCES public.batch_materials(id) ON DELETE SET NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uq_personal_notes_source_material
    ON public.personal_notes(user_id, source_material_id)
    WHERE source_material_id IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_batch_courses_batch_code
    ON public.batch_courses(batch_id, course_code);
CREATE INDEX IF NOT EXISTS idx_batch_materials_batch_course_created
    ON public.batch_materials(batch_id, course_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_batch_materials_uploaded_by
    ON public.batch_materials(uploaded_by);

ALTER TABLE public.batch_courses ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.batch_materials ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS batch_courses_select_members ON public.batch_courses;
CREATE POLICY batch_courses_select_members
ON public.batch_courses
FOR SELECT TO authenticated
USING (app_private.is_batch_member(batch_id) OR app_private.is_batch_admin(batch_id));

DROP POLICY IF EXISTS batch_courses_insert_managers ON public.batch_courses;
CREATE POLICY batch_courses_insert_managers
ON public.batch_courses
FOR INSERT TO authenticated
WITH CHECK (
    created_by = (SELECT auth.uid())
    AND app_private.can_manage_batch(batch_id)
);

DROP POLICY IF EXISTS batch_materials_select_members ON public.batch_materials;
CREATE POLICY batch_materials_select_members
ON public.batch_materials
FOR SELECT TO authenticated
USING (app_private.is_batch_member(batch_id) OR app_private.is_batch_admin(batch_id));

DROP POLICY IF EXISTS batch_materials_insert_managers ON public.batch_materials;
CREATE POLICY batch_materials_insert_managers
ON public.batch_materials
FOR INSERT TO authenticated
WITH CHECK (
    uploaded_by = (SELECT auth.uid())
    AND app_private.can_manage_batch(batch_id)
);

GRANT SELECT, INSERT ON public.batch_courses TO authenticated;
GRANT SELECT, INSERT ON public.batch_materials TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.personal_notes TO authenticated;

-- Private object access is deliberately independent from the public-table policies.
-- The path format is: batch UUID / course UUID / upload UUID / sanitized file name.
CREATE OR REPLACE FUNCTION app_private.can_access_batch_material_object(
    p_name text,
    p_manage boolean DEFAULT false
)
RETURNS boolean
LANGUAGE plpgsql
STABLE
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    folders text[];
    batch_id uuid;
    course_id uuid;
BEGIN
    folders := storage.foldername(p_name);
    IF folders IS NULL OR cardinality(folders) <> 3 THEN
        RETURN false;
    END IF;

    IF folders[1] !~* '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$'
       OR folders[2] !~* '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$'
       OR folders[3] !~* '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$' THEN
        RETURN false;
    END IF;

    batch_id := folders[1]::uuid;
    course_id := folders[2]::uuid;

    IF NOT EXISTS (
        SELECT 1
        FROM public.batch_courses course
        WHERE course.id = course_id AND course.batch_id = batch_id
    ) THEN
        RETURN false;
    END IF;

    IF p_manage THEN
        RETURN app_private.can_manage_batch(batch_id);
    END IF;

    RETURN app_private.is_batch_member(batch_id) OR app_private.is_batch_admin(batch_id);
END;
$$;

REVOKE ALL ON FUNCTION app_private.can_access_batch_material_object(text, boolean)
    FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION app_private.can_access_batch_material_object(text, boolean)
    TO authenticated;

INSERT INTO storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
VALUES (
    'batch-materials',
    'batch-materials',
    false,
    6291456,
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

DROP POLICY IF EXISTS batch_materials_storage_read_members ON storage.objects;
CREATE POLICY batch_materials_storage_read_members
ON storage.objects
FOR SELECT TO authenticated
USING (
    bucket_id = 'batch-materials'
    AND app_private.can_access_batch_material_object(name, false)
);

DROP POLICY IF EXISTS batch_materials_storage_upload_managers ON storage.objects;
CREATE POLICY batch_materials_storage_upload_managers
ON storage.objects
FOR INSERT TO authenticated
WITH CHECK (
    bucket_id = 'batch-materials'
    AND app_private.can_access_batch_material_object(name, true)
);

-- Failed metadata creation can clean up only the object uploaded by the same
-- representative in the same batch. This is not a general delete permission.
DROP POLICY IF EXISTS batch_materials_storage_cleanup_own_upload ON storage.objects;
CREATE POLICY batch_materials_storage_cleanup_own_upload
ON storage.objects
FOR DELETE TO authenticated
USING (
    bucket_id = 'batch-materials'
    AND owner_id = (SELECT auth.uid()::text)
    AND app_private.can_access_batch_material_object(name, true)
);
