-- Fix ambiguous PL/pgSQL names in the private batch-material Storage access helper.
-- V4 is already deployed in some environments; keep it immutable and correct the function forward.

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
    v_batch_id uuid;
    v_course_id uuid;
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

    v_batch_id := folders[1]::uuid;
    v_course_id := folders[2]::uuid;

    IF NOT EXISTS (
        SELECT 1
        FROM public.batch_courses AS course
        WHERE course.id = v_course_id
          AND course.batch_id = v_batch_id
    ) THEN
        RETURN false;
    END IF;

    IF p_manage THEN
        RETURN app_private.can_manage_batch(v_batch_id);
    END IF;

    RETURN app_private.is_batch_member(v_batch_id)
        OR app_private.is_batch_admin(v_batch_id);
END;
$$;

REVOKE ALL ON FUNCTION app_private.can_access_batch_material_object(text, boolean)
    FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION app_private.can_access_batch_material_object(text, boolean)
    TO authenticated;
