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
