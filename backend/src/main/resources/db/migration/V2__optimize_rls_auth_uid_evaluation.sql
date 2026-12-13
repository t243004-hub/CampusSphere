-- Optimize auth helper evaluation in row-level security policies.
-- Wrapping auth.uid() in a scalar SELECT lets PostgreSQL cache it per statement.

DROP POLICY IF EXISTS student_profiles_select_self ON public.student_profiles;
CREATE POLICY student_profiles_select_self ON public.student_profiles
    FOR SELECT TO authenticated USING (id = (SELECT auth.uid()));
DROP POLICY IF EXISTS student_profiles_insert_self ON public.student_profiles;
CREATE POLICY student_profiles_insert_self ON public.student_profiles
    FOR INSERT TO authenticated WITH CHECK (id = (SELECT auth.uid()));

DROP POLICY IF EXISTS personal_notes_select_self ON public.personal_notes;
CREATE POLICY personal_notes_select_self ON public.personal_notes
    FOR SELECT TO authenticated USING (user_id = (SELECT auth.uid()));
DROP POLICY IF EXISTS personal_notes_insert_self ON public.personal_notes;
CREATE POLICY personal_notes_insert_self ON public.personal_notes
    FOR INSERT TO authenticated WITH CHECK (user_id = (SELECT auth.uid()));
DROP POLICY IF EXISTS personal_notes_update_self ON public.personal_notes;
CREATE POLICY personal_notes_update_self ON public.personal_notes
    FOR UPDATE TO authenticated
    USING (user_id = (SELECT auth.uid()))
    WITH CHECK (user_id = (SELECT auth.uid()));
DROP POLICY IF EXISTS personal_notes_delete_self ON public.personal_notes;
CREATE POLICY personal_notes_delete_self ON public.personal_notes
    FOR DELETE TO authenticated USING (user_id = (SELECT auth.uid()));

DROP POLICY IF EXISTS personal_tasks_select_self ON public.personal_tasks;
CREATE POLICY personal_tasks_select_self ON public.personal_tasks
    FOR SELECT TO authenticated USING (user_id = (SELECT auth.uid()));
DROP POLICY IF EXISTS personal_tasks_insert_self ON public.personal_tasks;
CREATE POLICY personal_tasks_insert_self ON public.personal_tasks
    FOR INSERT TO authenticated WITH CHECK (user_id = (SELECT auth.uid()));
DROP POLICY IF EXISTS personal_tasks_update_self ON public.personal_tasks;
CREATE POLICY personal_tasks_update_self ON public.personal_tasks
    FOR UPDATE TO authenticated
    USING (user_id = (SELECT auth.uid()))
    WITH CHECK (user_id = (SELECT auth.uid()));
DROP POLICY IF EXISTS personal_tasks_delete_self ON public.personal_tasks;
CREATE POLICY personal_tasks_delete_self ON public.personal_tasks
    FOR DELETE TO authenticated USING (user_id = (SELECT auth.uid()));
