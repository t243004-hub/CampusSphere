-- A free-text department value collected during sign-up is not an authority
-- source. Department admin rights must come from a platform-approved mapping.
CREATE OR REPLACE FUNCTION app_private.is_batch_admin(p_batch_id uuid)
RETURNS boolean
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = ''
AS $$
    SELECT EXISTS (
        SELECT 1
        FROM public.student_profiles sp
        JOIN public.batch_communities bc ON bc.id = p_batch_id
        WHERE sp.id = (SELECT auth.uid())
          AND (
              sp.role = 'PLATFORM_ADMIN'
              OR (
                  sp.role = 'DEPARTMENT_ADMIN'
                  AND (
                      (bc.academic_department_id IS NOT NULL
                       AND app_private.is_academic_department_admin(bc.academic_department_id))
                      OR (
                          bc.academic_department_id IS NULL
                          AND EXISTS (
                              SELECT 1
                              FROM public.academic_department_admins ada
                              JOIN public.academic_departments department
                                ON department.id = ada.department_id
                              WHERE ada.user_id = sp.id
                                AND ada.is_active = true
                                AND upper(trim(department.code)) = upper(trim(bc.department))
                          )
                      )
                  )
              )
          )
    );
$$;

-- Department administrator assignments must go through the authenticated,
-- platform-admin-checked SECURITY DEFINER procedures from V10.
REVOKE INSERT, UPDATE, DELETE
ON TABLE public.academic_department_admins
FROM PUBLIC, anon, authenticated;

GRANT SELECT
ON TABLE public.academic_department_admins
TO authenticated;

REVOKE ALL ON FUNCTION app_private.assign_academic_department_admin(uuid, uuid)
    FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION app_private.assign_academic_department_admin(uuid, uuid)
    TO authenticated;

REVOKE ALL ON FUNCTION app_private.revoke_academic_department_admin(uuid, uuid)
    FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION app_private.revoke_academic_department_admin(uuid, uuid)
    TO authenticated;
