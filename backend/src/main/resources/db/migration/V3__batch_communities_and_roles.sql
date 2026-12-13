-- CampusSphere batch communities and batch-scoped CR/ACR membership.
CREATE SCHEMA IF NOT EXISTS app_private;
REVOKE ALL ON SCHEMA app_private FROM PUBLIC;
REVOKE ALL ON SCHEMA app_private FROM anon;
GRANT USAGE ON SCHEMA app_private TO authenticated;

CREATE TABLE IF NOT EXISTS public.batch_communities (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name varchar(160) NOT NULL,
    department varchar(120) NOT NULL,
    semester varchar(80) NOT NULL,
    description text NOT NULL DEFAULT '',
    invite_code varchar(16) NOT NULL UNIQUE,
    created_by uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE RESTRICT,
    is_active boolean NOT NULL DEFAULT true,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.batch_memberships (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    batch_id uuid NOT NULL REFERENCES public.batch_communities(id) ON DELETE CASCADE,
    user_id uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE CASCADE,
    membership_role varchar(20) NOT NULL DEFAULT 'STUDENT'
        CHECK (membership_role IN ('STUDENT', 'CR', 'ACR')),
    status varchar(20) NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('ACTIVE', 'LEFT')),
    appointed_by uuid REFERENCES public.student_profiles(id) ON DELETE SET NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uq_batch_memberships_batch_user UNIQUE(batch_id, user_id)
);

CREATE TABLE IF NOT EXISTS public.batch_announcements (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    batch_id uuid NOT NULL REFERENCES public.batch_communities(id) ON DELETE CASCADE,
    created_by uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE RESTRICT,
    title varchar(180) NOT NULL,
    announcement_type varchar(40) NOT NULL DEFAULT 'General',
    topic varchar(180) NOT NULL DEFAULT '',
    event_date date,
    start_time time,
    end_time time,
    syllabus text NOT NULL DEFAULT '',
    details text NOT NULL DEFAULT '',
    status varchar(20) NOT NULL DEFAULT 'PUBLISHED'
        CHECK (status IN ('PUBLISHED', 'SCHEDULED', 'CANCELLED')),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_batch_memberships_user_status
    ON public.batch_memberships(user_id, status, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_batch_memberships_batch_status
    ON public.batch_memberships(batch_id, status, created_at);
CREATE UNIQUE INDEX IF NOT EXISTS uq_batch_one_active_cr
    ON public.batch_memberships(batch_id)
    WHERE membership_role = 'CR' AND status = 'ACTIVE';
CREATE INDEX IF NOT EXISTS idx_batch_announcements_batch_created
    ON public.batch_announcements(batch_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_batch_communities_created_by
    ON public.batch_communities(created_by);
CREATE INDEX IF NOT EXISTS idx_batch_memberships_appointed_by
    ON public.batch_memberships(appointed_by);
CREATE INDEX IF NOT EXISTS idx_batch_announcements_created_by
    ON public.batch_announcements(created_by);

-- These narrowly scoped SECURITY DEFINER helpers avoid recursive membership RLS.
-- They return booleans only, use the verified request subject, and have a fixed search_path.
CREATE OR REPLACE FUNCTION app_private.is_batch_member(p_batch_id uuid)
RETURNS boolean
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = ''
AS $$
    SELECT EXISTS (
        SELECT 1
        FROM public.batch_memberships bm
        WHERE bm.batch_id = p_batch_id
          AND bm.user_id = (SELECT auth.uid())
          AND bm.status = 'ACTIVE'
    );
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
          )
    );
$$;

CREATE OR REPLACE FUNCTION app_private.can_manage_batch(p_batch_id uuid)
RETURNS boolean
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = ''
AS $$
    SELECT app_private.is_batch_admin(p_batch_id)
        OR EXISTS (
            SELECT 1
            FROM public.batch_memberships bm
            WHERE bm.batch_id = p_batch_id
              AND bm.user_id = (SELECT auth.uid())
              AND bm.status = 'ACTIVE'
              AND bm.membership_role IN ('CR', 'ACR')
        );
$$;

REVOKE ALL ON FUNCTION app_private.is_batch_member(uuid) FROM PUBLIC, anon;
REVOKE ALL ON FUNCTION app_private.is_batch_admin(uuid) FROM PUBLIC, anon;
REVOKE ALL ON FUNCTION app_private.can_manage_batch(uuid) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION app_private.is_batch_member(uuid) TO authenticated;
GRANT EXECUTE ON FUNCTION app_private.is_batch_admin(uuid) TO authenticated;
GRANT EXECUTE ON FUNCTION app_private.can_manage_batch(uuid) TO authenticated;

-- This private view exposes only non-sensitive member profile fields, and only to
-- someone who is an active member (or department/platform administrator) of that batch.
CREATE OR REPLACE VIEW app_private.batch_member_profiles
WITH (security_barrier = true)
AS
SELECT
    bm.batch_id,
    sp.id AS user_id,
    sp.full_name,
    sp.student_id,
    sp.department,
    sp.semester,
    bm.membership_role,
    bm.created_at AS joined_at
FROM public.batch_memberships bm
JOIN public.student_profiles sp ON sp.id = bm.user_id
WHERE bm.status = 'ACTIVE'
  AND (
      app_private.is_batch_member(bm.batch_id)
      OR app_private.is_batch_admin(bm.batch_id)
  );

REVOKE ALL ON app_private.batch_member_profiles FROM PUBLIC, anon;
GRANT SELECT ON app_private.batch_member_profiles TO authenticated;

ALTER TABLE public.batch_communities ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.batch_memberships ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.batch_announcements ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS batch_communities_select_member_or_join_code ON public.batch_communities;
CREATE POLICY batch_communities_select_member_or_join_code
ON public.batch_communities
FOR SELECT TO authenticated
USING (
    created_by = (SELECT auth.uid())
    OR app_private.is_batch_member(id)
    OR app_private.is_batch_admin(id)
    OR invite_code = nullif((SELECT current_setting('app.batch_join_code', true)), '')
);

DROP POLICY IF EXISTS batch_communities_insert_owner ON public.batch_communities;
CREATE POLICY batch_communities_insert_owner
ON public.batch_communities
FOR INSERT TO authenticated
WITH CHECK (created_by = (SELECT auth.uid()));

DROP POLICY IF EXISTS batch_communities_update_owner_or_admin ON public.batch_communities;
CREATE POLICY batch_communities_update_owner_or_admin
ON public.batch_communities
FOR UPDATE TO authenticated
USING (created_by = (SELECT auth.uid()) OR app_private.is_batch_admin(id))
WITH CHECK (created_by = (SELECT auth.uid()) OR app_private.is_batch_admin(id));

DROP POLICY IF EXISTS batch_communities_delete_admin ON public.batch_communities;
CREATE POLICY batch_communities_delete_admin
ON public.batch_communities
FOR DELETE TO authenticated
USING (app_private.is_batch_admin(id));

DROP POLICY IF EXISTS batch_memberships_select_batch_members ON public.batch_memberships;
CREATE POLICY batch_memberships_select_batch_members
ON public.batch_memberships
FOR SELECT TO authenticated
USING (
    user_id = (SELECT auth.uid())
    OR app_private.is_batch_member(batch_id)
    OR app_private.is_batch_admin(batch_id)
);

DROP POLICY IF EXISTS batch_memberships_insert_self_as_student ON public.batch_memberships;
CREATE POLICY batch_memberships_insert_self_as_student
ON public.batch_memberships
FOR INSERT TO authenticated
WITH CHECK (
    user_id = (SELECT auth.uid())
    AND membership_role = 'STUDENT'
    AND status = 'ACTIVE'
    AND EXISTS (
        SELECT 1
        FROM public.batch_communities bc
        WHERE bc.id = batch_id
          AND (
              bc.created_by = (SELECT auth.uid())
              OR bc.invite_code = nullif((SELECT current_setting('app.batch_join_code', true)), '')
          )
    )
);

DROP POLICY IF EXISTS batch_memberships_update_admin ON public.batch_memberships;
CREATE POLICY batch_memberships_update_admin
ON public.batch_memberships
FOR UPDATE TO authenticated
USING (app_private.is_batch_admin(batch_id))
WITH CHECK (app_private.is_batch_admin(batch_id));

DROP POLICY IF EXISTS batch_memberships_delete_self_or_admin ON public.batch_memberships;
CREATE POLICY batch_memberships_delete_self_or_admin
ON public.batch_memberships
FOR DELETE TO authenticated
USING (
    user_id = (SELECT auth.uid())
    OR app_private.is_batch_admin(batch_id)
);

DROP POLICY IF EXISTS batch_announcements_select_members ON public.batch_announcements;
CREATE POLICY batch_announcements_select_members
ON public.batch_announcements
FOR SELECT TO authenticated
USING (app_private.is_batch_member(batch_id) OR app_private.is_batch_admin(batch_id));

DROP POLICY IF EXISTS batch_announcements_insert_managers ON public.batch_announcements;
CREATE POLICY batch_announcements_insert_managers
ON public.batch_announcements
FOR INSERT TO authenticated
WITH CHECK (
    created_by = (SELECT auth.uid())
    AND app_private.can_manage_batch(batch_id)
);

DROP POLICY IF EXISTS batch_announcements_update_managers ON public.batch_announcements;
CREATE POLICY batch_announcements_update_managers
ON public.batch_announcements
FOR UPDATE TO authenticated
USING (app_private.can_manage_batch(batch_id))
WITH CHECK (app_private.can_manage_batch(batch_id));

DROP POLICY IF EXISTS batch_announcements_delete_managers ON public.batch_announcements;
CREATE POLICY batch_announcements_delete_managers
ON public.batch_announcements
FOR DELETE TO authenticated
USING (app_private.can_manage_batch(batch_id));

GRANT SELECT, INSERT, UPDATE, DELETE ON public.batch_communities TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.batch_memberships TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.batch_announcements TO authenticated;
