-- Persistent study groups and discussions scoped to active batch membership.

CREATE TABLE public.study_groups (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    batch_id uuid NOT NULL REFERENCES public.batch_communities(id) ON DELETE CASCADE,
    name varchar(100) NOT NULL,
    description varchar(1000) NOT NULL DEFAULT '',
    group_type varchar(24) NOT NULL CHECK (group_type IN ('STUDY','PROJECT','EXAM_PREPARATION')),
    visibility varchar(20) NOT NULL DEFAULT 'OPEN' CHECK (visibility IN ('OPEN','INVITE_ONLY')),
    invite_code varchar(16) NOT NULL UNIQUE,
    created_by uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE RESTRICT,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uq_study_groups_id_batch UNIQUE (id, batch_id)
);

CREATE TABLE public.study_group_memberships (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    group_id uuid NOT NULL,
    batch_id uuid NOT NULL,
    user_id uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE CASCADE,
    membership_role varchar(16) NOT NULL DEFAULT 'MEMBER' CHECK (membership_role IN ('OWNER','MEMBER')),
    status varchar(16) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','LEFT')),
    joined_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uq_study_group_user UNIQUE (group_id, user_id),
    CONSTRAINT fk_study_group_membership_group FOREIGN KEY (group_id, batch_id)
        REFERENCES public.study_groups(id, batch_id) ON DELETE CASCADE,
    CONSTRAINT fk_study_group_membership_batch_user FOREIGN KEY (batch_id, user_id)
        REFERENCES public.batch_memberships(batch_id, user_id) ON DELETE CASCADE
);

CREATE TABLE public.study_group_posts (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    group_id uuid NOT NULL,
    batch_id uuid NOT NULL,
    author_id uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE RESTRICT,
    content varchar(4000) NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uq_study_group_posts_id_group_batch UNIQUE (id, group_id, batch_id),
    CONSTRAINT fk_study_group_post_group FOREIGN KEY (group_id, batch_id)
        REFERENCES public.study_groups(id, batch_id) ON DELETE CASCADE
);

CREATE TABLE public.study_group_comments (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    post_id uuid NOT NULL,
    group_id uuid NOT NULL,
    batch_id uuid NOT NULL,
    author_id uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE RESTRICT,
    body varchar(2000) NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT fk_study_group_comment_post FOREIGN KEY (post_id, group_id, batch_id)
        REFERENCES public.study_group_posts(id, group_id, batch_id) ON DELETE CASCADE
);

CREATE INDEX idx_study_groups_batch_created ON public.study_groups(batch_id, created_at DESC);
CREATE INDEX idx_study_group_members_user ON public.study_group_memberships(user_id, status, joined_at DESC);
CREATE INDEX idx_study_group_posts_group_created ON public.study_group_posts(group_id, created_at DESC);
CREATE INDEX idx_study_group_comments_post_created ON public.study_group_comments(post_id, created_at);

CREATE OR REPLACE FUNCTION app_private.is_study_group_member(p_group_id uuid)
RETURNS boolean LANGUAGE sql STABLE SECURITY DEFINER SET search_path = ''
AS $$
    SELECT EXISTS (
        SELECT 1
        FROM public.study_group_memberships membership
        JOIN public.batch_memberships batch_membership
          ON batch_membership.batch_id = membership.batch_id
         AND batch_membership.user_id = membership.user_id
         AND batch_membership.status = 'ACTIVE'
        WHERE membership.group_id = p_group_id
          AND membership.user_id = (SELECT auth.uid())
          AND membership.status = 'ACTIVE'
    );
$$;

CREATE OR REPLACE FUNCTION app_private.can_manage_study_group(p_group_id uuid)
RETURNS boolean LANGUAGE sql STABLE SECURITY DEFINER SET search_path = ''
AS $$
    SELECT EXISTS (
        SELECT 1 FROM public.study_group_memberships membership
        JOIN public.batch_memberships batch_membership
          ON batch_membership.batch_id = membership.batch_id
         AND batch_membership.user_id = membership.user_id
         AND batch_membership.status = 'ACTIVE'
        WHERE membership.group_id = p_group_id
          AND membership.user_id = (SELECT auth.uid())
          AND membership.status = 'ACTIVE'
          AND membership.membership_role = 'OWNER'
    )
    OR EXISTS (
        SELECT 1 FROM public.study_groups study_group
        WHERE study_group.id = p_group_id
          AND app_private.is_batch_admin(study_group.batch_id)
    );
$$;

CREATE OR REPLACE FUNCTION app_private.study_group_member_count(p_group_id uuid)
RETURNS integer LANGUAGE sql STABLE SECURITY DEFINER SET search_path = ''
AS $$
    SELECT CASE WHEN EXISTS (
        SELECT 1 FROM public.study_groups study_group
        WHERE study_group.id = p_group_id
          AND (
              (study_group.visibility = 'OPEN' AND app_private.is_batch_member(study_group.batch_id))
              OR app_private.is_study_group_member(study_group.id)
              OR (study_group.created_by = (SELECT auth.uid()) AND app_private.is_batch_member(study_group.batch_id))
              OR app_private.is_batch_admin(study_group.batch_id)
          )
    ) THEN (
        SELECT count(*)::integer
        FROM public.study_group_memberships membership
        JOIN public.batch_memberships batch_membership
          ON batch_membership.batch_id = membership.batch_id
         AND batch_membership.user_id = membership.user_id
         AND batch_membership.status = 'ACTIVE'
        WHERE membership.group_id = p_group_id
          AND membership.status = 'ACTIVE'
    ) ELSE 0 END;
$$;

REVOKE ALL ON FUNCTION app_private.is_study_group_member(uuid) FROM PUBLIC, anon;
REVOKE ALL ON FUNCTION app_private.can_manage_study_group(uuid) FROM PUBLIC, anon;
REVOKE ALL ON FUNCTION app_private.study_group_member_count(uuid) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION app_private.is_study_group_member(uuid) TO authenticated;
GRANT EXECUTE ON FUNCTION app_private.can_manage_study_group(uuid) TO authenticated;
GRANT EXECUTE ON FUNCTION app_private.study_group_member_count(uuid) TO authenticated;

ALTER TABLE public.study_groups ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.study_group_memberships ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.study_group_posts ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.study_group_comments ENABLE ROW LEVEL SECURITY;

CREATE POLICY study_groups_select_batch_discovery ON public.study_groups
FOR SELECT TO authenticated
USING (
    (visibility = 'OPEN' AND app_private.is_batch_member(batch_id))
    OR app_private.is_study_group_member(id)
    OR (created_by = (SELECT auth.uid()) AND app_private.is_batch_member(batch_id))
    OR app_private.is_batch_admin(batch_id)
    OR (
        visibility = 'INVITE_ONLY'
        AND invite_code = nullif((SELECT current_setting('app.study_group_join_code', true)), '')
        AND app_private.is_batch_member(batch_id)
    )
);

CREATE POLICY study_groups_insert_batch_member ON public.study_groups
FOR INSERT TO authenticated
WITH CHECK (created_by = (SELECT auth.uid()) AND app_private.is_batch_member(batch_id));

CREATE POLICY study_groups_update_owner_or_admin ON public.study_groups
FOR UPDATE TO authenticated
USING (app_private.can_manage_study_group(id))
WITH CHECK (created_by = (SELECT auth.uid()) OR app_private.is_batch_admin(batch_id));

CREATE POLICY study_groups_delete_owner_or_admin ON public.study_groups
FOR DELETE TO authenticated
USING (app_private.can_manage_study_group(id));

CREATE POLICY study_group_memberships_select_group_members ON public.study_group_memberships
FOR SELECT TO authenticated
USING (
    user_id = (SELECT auth.uid())
    OR app_private.is_study_group_member(group_id)
    OR app_private.is_batch_admin(batch_id)
);

CREATE POLICY study_group_memberships_insert_self ON public.study_group_memberships
FOR INSERT TO authenticated
WITH CHECK (
    user_id = (SELECT auth.uid())
    AND status = 'ACTIVE'
    AND app_private.is_batch_member(batch_id)
    AND (
        (
            membership_role = 'OWNER'
            AND EXISTS (
                SELECT 1 FROM public.study_groups study_group
                WHERE study_group.id = study_group_memberships.group_id
                  AND study_group.batch_id = study_group_memberships.batch_id
                  AND study_group.created_by = (SELECT auth.uid())
            )
        )
        OR (
            membership_role = 'MEMBER'
            AND EXISTS (
                SELECT 1 FROM public.study_groups study_group
                WHERE study_group.id = study_group_memberships.group_id
                  AND study_group.batch_id = study_group_memberships.batch_id
                  AND (
                      study_group.visibility = 'OPEN'
                      OR study_group.invite_code = nullif(
                          (SELECT current_setting('app.study_group_join_code', true)), ''
                      )
                  )
            )
        )
    )
);

CREATE POLICY study_group_memberships_delete_self_or_manager ON public.study_group_memberships
FOR DELETE TO authenticated
USING (
    (user_id = (SELECT auth.uid()) AND membership_role <> 'OWNER')
    OR app_private.can_manage_study_group(group_id)
);

CREATE POLICY study_group_posts_select_members ON public.study_group_posts
FOR SELECT TO authenticated
USING (app_private.is_study_group_member(group_id) OR app_private.is_batch_admin(batch_id));

CREATE POLICY study_group_posts_insert_members ON public.study_group_posts
FOR INSERT TO authenticated
WITH CHECK (author_id = (SELECT auth.uid()) AND app_private.is_study_group_member(group_id));

CREATE POLICY study_group_posts_update_author_or_manager ON public.study_group_posts
FOR UPDATE TO authenticated
USING (author_id = (SELECT auth.uid()) OR app_private.can_manage_study_group(group_id))
WITH CHECK (author_id = (SELECT auth.uid()) OR app_private.can_manage_study_group(group_id));

CREATE POLICY study_group_posts_delete_author_or_manager ON public.study_group_posts
FOR DELETE TO authenticated
USING (author_id = (SELECT auth.uid()) OR app_private.can_manage_study_group(group_id));

CREATE POLICY study_group_comments_select_members ON public.study_group_comments
FOR SELECT TO authenticated
USING (app_private.is_study_group_member(group_id) OR app_private.is_batch_admin(batch_id));

CREATE POLICY study_group_comments_insert_members ON public.study_group_comments
FOR INSERT TO authenticated
WITH CHECK (author_id = (SELECT auth.uid()) AND app_private.is_study_group_member(group_id));

CREATE POLICY study_group_comments_delete_author_or_manager ON public.study_group_comments
FOR DELETE TO authenticated
USING (author_id = (SELECT auth.uid()) OR app_private.can_manage_study_group(group_id));

GRANT SELECT, INSERT, UPDATE, DELETE ON public.study_groups TO authenticated;
GRANT SELECT, INSERT, DELETE ON public.study_group_memberships TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.study_group_posts TO authenticated;
GRANT SELECT, INSERT, DELETE ON public.study_group_comments TO authenticated;
