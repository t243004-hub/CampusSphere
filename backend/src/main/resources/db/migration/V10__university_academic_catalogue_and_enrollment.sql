-- CampusSphere university catalogue, scoped administrators, and course enrollment.
-- All exposed public tables have RLS and explicit grants.

CREATE TABLE public.academic_universities (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name varchar(180) NOT NULL,
    slug varchar(90) NOT NULL UNIQUE,
    country_code char(2) NOT NULL DEFAULT 'BD',
    is_active boolean NOT NULL DEFAULT true,
    created_by uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE RESTRICT,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT ck_academic_university_slug CHECK (slug ~ '^[a-z0-9]+([a-z0-9-]*[a-z0-9])?$')
);

CREATE TABLE public.academic_departments (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    university_id uuid NOT NULL REFERENCES public.academic_universities(id) ON DELETE RESTRICT,
    code varchar(30) NOT NULL,
    name varchar(180) NOT NULL,
    description text NOT NULL DEFAULT '',
    is_active boolean NOT NULL DEFAULT true,
    created_by uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE RESTRICT,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uq_academic_departments_university_code UNIQUE (university_id, code),
    CONSTRAINT uq_academic_departments_id_university UNIQUE (id, university_id)
);

CREATE TABLE public.academic_department_admins (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    department_id uuid NOT NULL REFERENCES public.academic_departments(id) ON DELETE CASCADE,
    user_id uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE CASCADE,
    assigned_by uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE RESTRICT,
    is_active boolean NOT NULL DEFAULT true,
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uq_academic_department_admin UNIQUE (department_id, user_id)
);

CREATE TABLE public.academic_programs (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    department_id uuid NOT NULL REFERENCES public.academic_departments(id) ON DELETE RESTRICT,
    code varchar(40) NOT NULL,
    name varchar(180) NOT NULL,
    degree_level varchar(40) NOT NULL DEFAULT 'UNDERGRADUATE'
        CHECK (degree_level IN ('UNDERGRADUATE', 'POSTGRADUATE', 'DIPLOMA', 'DOCTORAL', 'OTHER')),
    duration_semesters smallint CHECK (duration_semesters BETWEEN 1 AND 24),
    is_active boolean NOT NULL DEFAULT true,
    created_by uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE RESTRICT,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uq_academic_programs_department_code UNIQUE (department_id, code),
    CONSTRAINT uq_academic_programs_id_department UNIQUE (id, department_id)
);

CREATE TABLE public.academic_terms (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    department_id uuid NOT NULL REFERENCES public.academic_departments(id) ON DELETE RESTRICT,
    program_id uuid,
    academic_year varchar(20) NOT NULL,
    term_name varchar(80) NOT NULL,
    semester_number smallint CHECK (semester_number BETWEEN 1 AND 16),
    starts_on date,
    ends_on date,
    status varchar(20) NOT NULL DEFAULT 'PLANNED'
        CHECK (status IN ('PLANNED', 'ACTIVE', 'COMPLETED', 'CANCELLED')),
    is_active boolean NOT NULL DEFAULT true,
    created_by uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE RESTRICT,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT fk_academic_terms_program_department
        FOREIGN KEY (program_id, department_id)
        REFERENCES public.academic_programs(id, department_id) ON DELETE RESTRICT,
    CONSTRAINT ck_academic_term_dates CHECK (starts_on IS NULL OR ends_on IS NULL OR ends_on >= starts_on),
    CONSTRAINT uq_academic_terms_department_year_name UNIQUE (department_id, academic_year, term_name),
    CONSTRAINT uq_academic_terms_id_department UNIQUE (id, department_id)
);

CREATE TABLE public.academic_courses (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    department_id uuid NOT NULL REFERENCES public.academic_departments(id) ON DELETE RESTRICT,
    code varchar(40) NOT NULL,
    title varchar(180) NOT NULL,
    credits numeric(4,1) NOT NULL DEFAULT 0 CHECK (credits BETWEEN 0 AND 30),
    description text NOT NULL DEFAULT '',
    is_active boolean NOT NULL DEFAULT true,
    created_by uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE RESTRICT,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uq_academic_courses_department_code UNIQUE (department_id, code),
    CONSTRAINT uq_academic_courses_id_department UNIQUE (id, department_id)
);

CREATE TABLE public.academic_course_offerings (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    department_id uuid NOT NULL,
    academic_term_id uuid NOT NULL,
    course_id uuid NOT NULL,
    section_code varchar(30) NOT NULL DEFAULT 'A',
    instructor_name varchar(160) NOT NULL DEFAULT '',
    capacity integer CHECK (capacity IS NULL OR capacity BETWEEN 1 AND 1000),
    is_active boolean NOT NULL DEFAULT true,
    created_by uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE RESTRICT,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT fk_course_offerings_term_department
        FOREIGN KEY (academic_term_id, department_id)
        REFERENCES public.academic_terms(id, department_id) ON DELETE RESTRICT,
    CONSTRAINT fk_course_offerings_course_department
        FOREIGN KEY (course_id, department_id)
        REFERENCES public.academic_courses(id, department_id) ON DELETE RESTRICT,
    CONSTRAINT uq_academic_course_offering UNIQUE (academic_term_id, course_id, section_code),
    CONSTRAINT uq_academic_course_offerings_id_term UNIQUE (id, academic_term_id)
);

ALTER TABLE public.batch_communities
    ADD COLUMN academic_department_id uuid,
    ADD COLUMN academic_program_id uuid,
    ADD COLUMN academic_term_id uuid,
    ADD COLUMN is_official boolean NOT NULL DEFAULT false,
    ADD CONSTRAINT fk_batch_communities_academic_term_department
        FOREIGN KEY (academic_term_id, academic_department_id)
        REFERENCES public.academic_terms(id, department_id) ON DELETE RESTRICT,
    ADD CONSTRAINT fk_batch_communities_academic_program_department
        FOREIGN KEY (academic_program_id, academic_department_id)
        REFERENCES public.academic_programs(id, department_id) ON DELETE RESTRICT,
    ADD CONSTRAINT ck_official_batch_academic_links CHECK (
        (is_official = false AND academic_department_id IS NULL
            AND academic_program_id IS NULL AND academic_term_id IS NULL)
        OR
        (is_official = true AND academic_department_id IS NOT NULL
            AND academic_term_id IS NOT NULL)
    );

CREATE UNIQUE INDEX uq_one_official_batch_per_term
    ON public.batch_communities(academic_term_id)
    WHERE is_official = true AND academic_term_id IS NOT NULL;

ALTER TABLE public.batch_courses
    ADD COLUMN catalogue_course_id uuid
        REFERENCES public.academic_courses(id) ON DELETE RESTRICT;

CREATE UNIQUE INDEX uq_batch_course_catalogue_course
    ON public.batch_courses(batch_id, catalogue_course_id)
    WHERE catalogue_course_id IS NOT NULL;

CREATE TABLE public.academic_course_enrollments (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    course_offering_id uuid NOT NULL REFERENCES public.academic_course_offerings(id) ON DELETE RESTRICT,
    batch_id uuid NOT NULL REFERENCES public.batch_communities(id) ON DELETE CASCADE,
    user_id uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE CASCADE,
    status varchar(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'DROPPED')),
    enrolled_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uq_academic_course_enrollment UNIQUE (course_offering_id, user_id)
);

CREATE INDEX idx_academic_departments_university_active
    ON public.academic_departments(university_id, is_active, code);
CREATE INDEX idx_academic_programs_department_active
    ON public.academic_programs(department_id, is_active, code);
CREATE INDEX idx_academic_terms_department_status
    ON public.academic_terms(department_id, status, starts_on);
CREATE INDEX idx_academic_courses_department_active
    ON public.academic_courses(department_id, is_active, code);
CREATE INDEX idx_academic_course_offerings_term_active
    ON public.academic_course_offerings(academic_term_id, is_active);
CREATE INDEX idx_academic_department_admins_user_active
    ON public.academic_department_admins(user_id, is_active);
CREATE INDEX idx_academic_course_enrollments_user
    ON public.academic_course_enrollments(user_id, status, enrolled_at DESC);
CREATE INDEX idx_academic_course_enrollments_batch
    ON public.academic_course_enrollments(batch_id, course_offering_id);

CREATE OR REPLACE FUNCTION app_private.is_academic_platform_admin()
RETURNS boolean
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = ''
AS $$
    SELECT EXISTS (
        SELECT 1 FROM public.student_profiles sp
        WHERE sp.id = (SELECT auth.uid()) AND sp.role = 'PLATFORM_ADMIN'
    );
$$;

CREATE OR REPLACE FUNCTION app_private.is_academic_department_admin(p_department_id uuid)
RETURNS boolean
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = ''
AS $$
    SELECT EXISTS (
        SELECT 1
        FROM public.academic_department_admins ada
        JOIN public.student_profiles sp ON sp.id = ada.user_id
        WHERE ada.department_id = p_department_id
          AND ada.user_id = (SELECT auth.uid())
          AND ada.is_active = true
          AND sp.role = 'DEPARTMENT_ADMIN'
    );
$$;

CREATE OR REPLACE FUNCTION app_private.can_manage_academic_department(p_department_id uuid)
RETURNS boolean
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = ''
AS $$
    SELECT app_private.is_academic_platform_admin()
        OR app_private.is_academic_department_admin(p_department_id);
$$;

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
              OR (sp.role = 'DEPARTMENT_ADMIN' AND sp.department = bc.department)
              OR (bc.academic_department_id IS NOT NULL
                  AND app_private.is_academic_department_admin(bc.academic_department_id))
          )
    );
$$;

REVOKE ALL ON FUNCTION app_private.is_academic_platform_admin() FROM PUBLIC, anon;
REVOKE ALL ON FUNCTION app_private.is_academic_department_admin(uuid) FROM PUBLIC, anon;
REVOKE ALL ON FUNCTION app_private.can_manage_academic_department(uuid) FROM PUBLIC, anon;
REVOKE ALL ON FUNCTION app_private.is_batch_admin(uuid) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION app_private.is_academic_platform_admin() TO authenticated;
GRANT EXECUTE ON FUNCTION app_private.is_academic_department_admin(uuid) TO authenticated;
GRANT EXECUTE ON FUNCTION app_private.can_manage_academic_department(uuid) TO authenticated;
GRANT EXECUTE ON FUNCTION app_private.is_batch_admin(uuid) TO authenticated;

ALTER TABLE public.academic_universities ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.academic_departments ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.academic_department_admins ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.academic_programs ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.academic_terms ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.academic_courses ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.academic_course_offerings ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.academic_course_enrollments ENABLE ROW LEVEL SECURITY;

CREATE POLICY academic_universities_select_active
ON public.academic_universities FOR SELECT TO authenticated
USING (is_active = true OR app_private.is_academic_platform_admin());
CREATE POLICY academic_universities_insert_platform
ON public.academic_universities FOR INSERT TO authenticated
WITH CHECK (app_private.is_academic_platform_admin() AND created_by = (SELECT auth.uid()));
CREATE POLICY academic_universities_update_platform
ON public.academic_universities FOR UPDATE TO authenticated
USING (app_private.is_academic_platform_admin())
WITH CHECK (app_private.is_academic_platform_admin());
CREATE POLICY academic_universities_delete_platform
ON public.academic_universities FOR DELETE TO authenticated
USING (app_private.is_academic_platform_admin());

CREATE POLICY academic_departments_select_active
ON public.academic_departments FOR SELECT TO authenticated
USING (is_active = true OR app_private.can_manage_academic_department(id));
CREATE POLICY academic_departments_insert_platform
ON public.academic_departments FOR INSERT TO authenticated
WITH CHECK (app_private.is_academic_platform_admin() AND created_by = (SELECT auth.uid()));
CREATE POLICY academic_departments_update_platform
ON public.academic_departments FOR UPDATE TO authenticated
USING (app_private.is_academic_platform_admin())
WITH CHECK (app_private.is_academic_platform_admin());
CREATE POLICY academic_departments_delete_platform
ON public.academic_departments FOR DELETE TO authenticated
USING (app_private.is_academic_platform_admin());

CREATE POLICY academic_department_admins_select_own_or_platform
ON public.academic_department_admins FOR SELECT TO authenticated
USING (user_id = (SELECT auth.uid()) OR app_private.is_academic_platform_admin());
CREATE POLICY academic_department_admins_insert_platform
ON public.academic_department_admins FOR INSERT TO authenticated
WITH CHECK (app_private.is_academic_platform_admin() AND assigned_by = (SELECT auth.uid()));
CREATE POLICY academic_department_admins_delete_platform
ON public.academic_department_admins FOR DELETE TO authenticated
USING (app_private.is_academic_platform_admin());

CREATE POLICY academic_programs_select_active
ON public.academic_programs FOR SELECT TO authenticated
USING (is_active = true OR app_private.can_manage_academic_department(department_id));
CREATE POLICY academic_programs_insert_department
ON public.academic_programs FOR INSERT TO authenticated
WITH CHECK (app_private.can_manage_academic_department(department_id)
    AND created_by = (SELECT auth.uid()));
CREATE POLICY academic_programs_update_department
ON public.academic_programs FOR UPDATE TO authenticated
USING (app_private.can_manage_academic_department(department_id))
WITH CHECK (app_private.can_manage_academic_department(department_id));
CREATE POLICY academic_programs_delete_department
ON public.academic_programs FOR DELETE TO authenticated
USING (app_private.can_manage_academic_department(department_id));

CREATE POLICY academic_terms_select_active
ON public.academic_terms FOR SELECT TO authenticated
USING (is_active = true OR app_private.can_manage_academic_department(department_id));
CREATE POLICY academic_terms_insert_department
ON public.academic_terms FOR INSERT TO authenticated
WITH CHECK (app_private.can_manage_academic_department(department_id)
    AND created_by = (SELECT auth.uid()));
CREATE POLICY academic_terms_update_department
ON public.academic_terms FOR UPDATE TO authenticated
USING (app_private.can_manage_academic_department(department_id))
WITH CHECK (app_private.can_manage_academic_department(department_id));
CREATE POLICY academic_terms_delete_department
ON public.academic_terms FOR DELETE TO authenticated
USING (app_private.can_manage_academic_department(department_id));

CREATE POLICY academic_courses_select_active
ON public.academic_courses FOR SELECT TO authenticated
USING (is_active = true OR app_private.can_manage_academic_department(department_id));
CREATE POLICY academic_courses_insert_department
ON public.academic_courses FOR INSERT TO authenticated
WITH CHECK (app_private.can_manage_academic_department(department_id)
    AND created_by = (SELECT auth.uid()));
CREATE POLICY academic_courses_update_department
ON public.academic_courses FOR UPDATE TO authenticated
USING (app_private.can_manage_academic_department(department_id))
WITH CHECK (app_private.can_manage_academic_department(department_id));
CREATE POLICY academic_courses_delete_department
ON public.academic_courses FOR DELETE TO authenticated
USING (app_private.can_manage_academic_department(department_id));

CREATE POLICY academic_course_offerings_select_active
ON public.academic_course_offerings FOR SELECT TO authenticated
USING (is_active = true OR app_private.can_manage_academic_department(department_id));
CREATE POLICY academic_course_offerings_insert_department
ON public.academic_course_offerings FOR INSERT TO authenticated
WITH CHECK (app_private.can_manage_academic_department(department_id)
    AND created_by = (SELECT auth.uid()));
CREATE POLICY academic_course_offerings_update_department
ON public.academic_course_offerings FOR UPDATE TO authenticated
USING (app_private.can_manage_academic_department(department_id))
WITH CHECK (app_private.can_manage_academic_department(department_id));
CREATE POLICY academic_course_offerings_delete_department
ON public.academic_course_offerings FOR DELETE TO authenticated
USING (app_private.can_manage_academic_department(department_id));

CREATE POLICY academic_course_enrollments_select_own_or_admin
ON public.academic_course_enrollments FOR SELECT TO authenticated
USING (
    user_id = (SELECT auth.uid())
    OR EXISTS (
        SELECT 1 FROM public.academic_course_offerings offering
        WHERE offering.id = course_offering_id
          AND app_private.can_manage_academic_department(offering.department_id)
    )
);
CREATE POLICY academic_course_enrollments_insert_self_in_official_batch
ON public.academic_course_enrollments FOR INSERT TO authenticated
WITH CHECK (
    user_id = (SELECT auth.uid())
    AND status = 'ACTIVE'
    AND app_private.is_batch_member(batch_id)
    AND EXISTS (
        SELECT 1
        FROM public.batch_communities bc
        JOIN public.academic_course_offerings offering
          ON offering.id = course_offering_id
         AND offering.academic_term_id = bc.academic_term_id
         AND offering.department_id = bc.academic_department_id
         AND offering.is_active = true
        WHERE bc.id = batch_id
          AND bc.is_official = true
    )
);
CREATE POLICY academic_course_enrollments_delete_own_or_admin
ON public.academic_course_enrollments FOR DELETE TO authenticated
USING (
    user_id = (SELECT auth.uid())
    OR EXISTS (
        SELECT 1 FROM public.academic_course_offerings offering
        WHERE offering.id = course_offering_id
          AND app_private.can_manage_academic_department(offering.department_id)
    )
);

REVOKE ALL ON TABLE
    public.academic_universities,
    public.academic_departments,
    public.academic_department_admins,
    public.academic_programs,
    public.academic_terms,
    public.academic_courses,
    public.academic_course_offerings,
    public.academic_course_enrollments
FROM PUBLIC, anon, authenticated;

-- Preserve the original creator identity and update timestamps when a
-- catalogue administrator edits an existing institutional record.
CREATE OR REPLACE FUNCTION app_private.preserve_academic_catalogue_creator()
RETURNS trigger
LANGUAGE plpgsql
SET search_path = ''
AS $$
BEGIN
    IF TG_OP = 'UPDATE' THEN
        NEW.created_by := OLD.created_by;
        NEW.updated_at := now();
    END IF;
    RETURN NEW;
END;
$$;

REVOKE ALL ON FUNCTION app_private.preserve_academic_catalogue_creator()
    FROM PUBLIC, anon, authenticated;

CREATE TRIGGER trg_academic_universities_preserve_creator
BEFORE UPDATE ON public.academic_universities
FOR EACH ROW EXECUTE FUNCTION app_private.preserve_academic_catalogue_creator();
CREATE TRIGGER trg_academic_departments_preserve_creator
BEFORE UPDATE ON public.academic_departments
FOR EACH ROW EXECUTE FUNCTION app_private.preserve_academic_catalogue_creator();
CREATE TRIGGER trg_academic_programs_preserve_creator
BEFORE UPDATE ON public.academic_programs
FOR EACH ROW EXECUTE FUNCTION app_private.preserve_academic_catalogue_creator();
CREATE TRIGGER trg_academic_terms_preserve_creator
BEFORE UPDATE ON public.academic_terms
FOR EACH ROW EXECUTE FUNCTION app_private.preserve_academic_catalogue_creator();
CREATE TRIGGER trg_academic_courses_preserve_creator
BEFORE UPDATE ON public.academic_courses
FOR EACH ROW EXECUTE FUNCTION app_private.preserve_academic_catalogue_creator();
CREATE TRIGGER trg_academic_course_offerings_preserve_creator
BEFORE UPDATE ON public.academic_course_offerings
FOR EACH ROW EXECUTE FUNCTION app_private.preserve_academic_catalogue_creator();

GRANT SELECT, INSERT, UPDATE, DELETE ON public.academic_universities TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.academic_departments TO authenticated;
GRANT SELECT, INSERT, DELETE ON public.academic_department_admins TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.academic_programs TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.academic_terms TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.academic_courses TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.academic_course_offerings TO authenticated;
GRANT SELECT ON public.academic_course_enrollments TO authenticated;

-- A student may edit only their display name. Academic identifiers and roles remain admin-controlled.
DROP POLICY IF EXISTS student_profiles_update_self_name ON public.student_profiles;
CREATE POLICY student_profiles_update_self_name
ON public.student_profiles FOR UPDATE TO authenticated
USING (id = (SELECT auth.uid()))
WITH CHECK (id = (SELECT auth.uid()));
GRANT UPDATE (full_name) ON public.student_profiles TO authenticated;


-- Department administrator assignment is a privileged operation. The function
-- validates the caller in the database and never trusts client-supplied role claims.
CREATE OR REPLACE FUNCTION app_private.assign_academic_department_admin(
    p_department_id uuid,
    p_user_id uuid
)
RETURNS boolean
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
BEGIN
    IF (SELECT auth.uid()) IS NULL OR NOT app_private.is_academic_platform_admin() THEN
        RAISE EXCEPTION 'Only a platform administrator can assign department administrators'
            USING ERRCODE = '42501';
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM public.academic_departments
        WHERE id = p_department_id AND is_active = true
    ) THEN
        RAISE EXCEPTION 'Academic department not found or inactive'
            USING ERRCODE = '23503';
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM public.student_profiles
        WHERE id = p_user_id AND role IN ('STUDENT', 'DEPARTMENT_ADMIN')
    ) THEN
        RAISE EXCEPTION 'Target account cannot be assigned as a department administrator'
            USING ERRCODE = '23514';
    END IF;

    UPDATE public.student_profiles
       SET role = 'DEPARTMENT_ADMIN', updated_at = now()
     WHERE id = p_user_id;

    INSERT INTO public.academic_department_admins
        (department_id, user_id, assigned_by, is_active)
    VALUES (p_department_id, p_user_id, (SELECT auth.uid()), true)
    ON CONFLICT (department_id, user_id)
    DO UPDATE SET assigned_by = EXCLUDED.assigned_by, is_active = true;
    RETURN true;
END;
$$;

CREATE OR REPLACE FUNCTION app_private.revoke_academic_department_admin(
    p_department_id uuid,
    p_user_id uuid
)
RETURNS boolean
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
BEGIN
    IF (SELECT auth.uid()) IS NULL OR NOT app_private.is_academic_platform_admin() THEN
        RAISE EXCEPTION 'Only a platform administrator can revoke department administrators'
            USING ERRCODE = '42501';
    END IF;

    DELETE FROM public.academic_department_admins
     WHERE department_id = p_department_id AND user_id = p_user_id;

    UPDATE public.student_profiles
       SET role = 'STUDENT', updated_at = now()
     WHERE id = p_user_id
       AND role = 'DEPARTMENT_ADMIN'
       AND NOT EXISTS (
           SELECT 1 FROM public.academic_department_admins
           WHERE user_id = p_user_id AND is_active = true
       );
    RETURN true;
END;
$$;

REVOKE ALL ON FUNCTION app_private.assign_academic_department_admin(uuid, uuid)
    FROM PUBLIC, anon, authenticated;
REVOKE ALL ON FUNCTION app_private.revoke_academic_department_admin(uuid, uuid)
    FROM PUBLIC, anon, authenticated;
GRANT EXECUTE ON FUNCTION app_private.assign_academic_department_admin(uuid, uuid)
    TO authenticated;
GRANT EXECUTE ON FUNCTION app_private.revoke_academic_department_admin(uuid, uuid)
    TO authenticated;

-- Course enrollment is executed through narrowly scoped RPCs so capacity checks
-- and the active-batch/term relationship are atomic and cannot be bypassed.
CREATE OR REPLACE FUNCTION app_private.enroll_academic_course(
    p_course_offering_id uuid,
    p_batch_id uuid
)
RETURNS uuid
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    actor_id uuid := auth.uid();
    offering_department uuid;
    offering_term uuid;
    offering_capacity integer;
    current_count integer;
    existing_status varchar(20);
    enrollment_id uuid;
BEGIN
    IF actor_id IS NULL THEN
        RAISE EXCEPTION 'Sign in to enroll in a course'
            USING ERRCODE = '28000';
    END IF;

    IF NOT app_private.is_batch_member(p_batch_id) THEN
        RAISE EXCEPTION 'Join the official batch before enrolling'
            USING ERRCODE = '42501';
    END IF;

    SELECT department_id, academic_term_id, capacity
      INTO offering_department, offering_term, offering_capacity
      FROM public.academic_course_offerings
     WHERE id = p_course_offering_id AND is_active = true
     FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Active course offering not found'
            USING ERRCODE = 'P0002';
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM public.batch_communities bc
        WHERE bc.id = p_batch_id
          AND bc.is_official = true
          AND bc.academic_term_id = offering_term
          AND bc.academic_department_id = offering_department
    ) THEN
        RAISE EXCEPTION 'Course offering does not belong to this official batch term'
            USING ERRCODE = '23514';
    END IF;

    SELECT id, status INTO enrollment_id, existing_status
      FROM public.academic_course_enrollments
     WHERE course_offering_id = p_course_offering_id AND user_id = actor_id
     FOR UPDATE;

    IF enrollment_id IS NOT NULL AND existing_status = 'ACTIVE' THEN
        RETURN enrollment_id;
    END IF;

    IF offering_capacity IS NOT NULL THEN
        SELECT count(*)::integer INTO current_count
          FROM public.academic_course_enrollments
         WHERE course_offering_id = p_course_offering_id AND status = 'ACTIVE';
        IF current_count >= offering_capacity THEN
            RAISE EXCEPTION 'This course offering has reached its enrollment capacity'
                USING ERRCODE = '23514';
        END IF;
    END IF;

    IF enrollment_id IS NOT NULL THEN
        UPDATE public.academic_course_enrollments
           SET status = 'ACTIVE', batch_id = p_batch_id, enrolled_at = now()
         WHERE id = enrollment_id;
        RETURN enrollment_id;
    END IF;

    INSERT INTO public.academic_course_enrollments
        (course_offering_id, batch_id, user_id, status)
    VALUES (p_course_offering_id, p_batch_id, actor_id, 'ACTIVE')
    RETURNING id INTO enrollment_id;

    RETURN enrollment_id;
END;
$$;

CREATE OR REPLACE FUNCTION app_private.drop_academic_course(
    p_course_offering_id uuid
)
RETURNS boolean
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
BEGIN
    IF (SELECT auth.uid()) IS NULL THEN
        RAISE EXCEPTION 'Sign in to update course enrollment'
            USING ERRCODE = '28000';
    END IF;

    UPDATE public.academic_course_enrollments
       SET status = 'DROPPED'
     WHERE course_offering_id = p_course_offering_id
       AND user_id = (SELECT auth.uid())
       AND status = 'ACTIVE';
    RETURN true;
END;
$$;

REVOKE ALL ON FUNCTION app_private.enroll_academic_course(uuid, uuid)
    FROM PUBLIC, anon, authenticated;
REVOKE ALL ON FUNCTION app_private.drop_academic_course(uuid)
    FROM PUBLIC, anon, authenticated;
GRANT EXECUTE ON FUNCTION app_private.enroll_academic_course(uuid, uuid)
    TO authenticated;
GRANT EXECUTE ON FUNCTION app_private.drop_academic_course(uuid)
    TO authenticated;

REVOKE INSERT, UPDATE, DELETE ON public.academic_course_enrollments FROM authenticated;
GRANT SELECT ON public.academic_course_enrollments TO authenticated;
