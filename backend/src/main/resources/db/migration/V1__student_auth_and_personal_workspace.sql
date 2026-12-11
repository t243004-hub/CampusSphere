-- Supabase Auth-linked student profiles and private personal workspace.
CREATE TABLE IF NOT EXISTS public.student_profiles (
    id uuid PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    email text NOT NULL,
    full_name text NOT NULL DEFAULT 'CampusSphere Student',
    student_id text,
    department text,
    semester text,
    role text NOT NULL DEFAULT 'STUDENT'
        CHECK (role IN ('STUDENT', 'CR', 'ACR', 'DEPARTMENT_ADMIN', 'PLATFORM_ADMIN')),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.personal_notes (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE CASCADE,
    title varchar(180) NOT NULL,
    course_code varchar(40) NOT NULL,
    body text NOT NULL DEFAULT '',
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.personal_tasks (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE CASCADE,
    title varchar(180) NOT NULL,
    course_code varchar(40) NOT NULL,
    description text NOT NULL DEFAULT '',
    due_date date,
    priority varchar(20) NOT NULL DEFAULT 'Medium' CHECK (priority IN ('High', 'Medium', 'Low')),
    is_done boolean NOT NULL DEFAULT false,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_personal_notes_user_updated ON public.personal_notes(user_id, updated_at DESC);
CREATE INDEX IF NOT EXISTS idx_personal_tasks_user_updated ON public.personal_tasks(user_id, updated_at DESC);
CREATE INDEX IF NOT EXISTS idx_personal_notes_course ON public.personal_notes(user_id, course_code);
CREATE INDEX IF NOT EXISTS idx_personal_tasks_course ON public.personal_tasks(user_id, course_code);

ALTER TABLE public.student_profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.personal_notes ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.personal_tasks ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS student_profiles_select_self ON public.student_profiles;
CREATE POLICY student_profiles_select_self ON public.student_profiles
    FOR SELECT TO authenticated USING (id = auth.uid());
DROP POLICY IF EXISTS student_profiles_insert_self ON public.student_profiles;
CREATE POLICY student_profiles_insert_self ON public.student_profiles
    FOR INSERT TO authenticated WITH CHECK (id = auth.uid());

DROP POLICY IF EXISTS personal_notes_select_self ON public.personal_notes;
CREATE POLICY personal_notes_select_self ON public.personal_notes
    FOR SELECT TO authenticated USING (user_id = auth.uid());
DROP POLICY IF EXISTS personal_notes_insert_self ON public.personal_notes;
CREATE POLICY personal_notes_insert_self ON public.personal_notes
    FOR INSERT TO authenticated WITH CHECK (user_id = auth.uid());
DROP POLICY IF EXISTS personal_notes_update_self ON public.personal_notes;
CREATE POLICY personal_notes_update_self ON public.personal_notes
    FOR UPDATE TO authenticated USING (user_id = auth.uid()) WITH CHECK (user_id = auth.uid());
DROP POLICY IF EXISTS personal_notes_delete_self ON public.personal_notes;
CREATE POLICY personal_notes_delete_self ON public.personal_notes
    FOR DELETE TO authenticated USING (user_id = auth.uid());

DROP POLICY IF EXISTS personal_tasks_select_self ON public.personal_tasks;
CREATE POLICY personal_tasks_select_self ON public.personal_tasks
    FOR SELECT TO authenticated USING (user_id = auth.uid());
DROP POLICY IF EXISTS personal_tasks_insert_self ON public.personal_tasks;
CREATE POLICY personal_tasks_insert_self ON public.personal_tasks
    FOR INSERT TO authenticated WITH CHECK (user_id = auth.uid());
DROP POLICY IF EXISTS personal_tasks_update_self ON public.personal_tasks;
CREATE POLICY personal_tasks_update_self ON public.personal_tasks
    FOR UPDATE TO authenticated USING (user_id = auth.uid()) WITH CHECK (user_id = auth.uid());
DROP POLICY IF EXISTS personal_tasks_delete_self ON public.personal_tasks;
CREATE POLICY personal_tasks_delete_self ON public.personal_tasks
    FOR DELETE TO authenticated USING (user_id = auth.uid());

-- Students may read their profile but cannot assign themselves CR/admin privileges.
GRANT SELECT ON public.student_profiles TO authenticated;
GRANT INSERT (id, email, full_name, student_id, department, semester, created_at, updated_at)
    ON public.student_profiles TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.personal_notes TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.personal_tasks TO authenticated;
