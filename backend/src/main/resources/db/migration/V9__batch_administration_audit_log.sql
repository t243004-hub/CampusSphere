-- Append-only audit trail for sensitive academic and collaboration actions.

CREATE TABLE public.batch_audit_log (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    batch_id uuid NOT NULL REFERENCES public.batch_communities(id) ON DELETE CASCADE,
    actor_id uuid REFERENCES public.student_profiles(id) ON DELETE SET NULL,
    action varchar(64) NOT NULL,
    entity_type varchar(48) NOT NULL,
    entity_id uuid,
    summary varchar(500) NOT NULL,
    metadata jsonb NOT NULL DEFAULT '{}'::jsonb,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX idx_batch_audit_log_batch_created
    ON public.batch_audit_log(batch_id, created_at DESC);
CREATE INDEX idx_batch_audit_log_batch_action
    ON public.batch_audit_log(batch_id, action, created_at DESC);

ALTER TABLE public.batch_audit_log ENABLE ROW LEVEL SECURITY;

CREATE POLICY batch_audit_log_admin_select
ON public.batch_audit_log
FOR SELECT TO authenticated
USING (app_private.is_batch_admin(batch_id));

REVOKE ALL ON TABLE public.batch_audit_log FROM PUBLIC, anon, authenticated;
GRANT SELECT ON public.batch_audit_log TO authenticated;

CREATE OR REPLACE FUNCTION app_private.write_batch_audit(
    p_batch_id uuid,
    p_actor_id uuid,
    p_action text,
    p_entity_type text,
    p_entity_id uuid,
    p_summary text,
    p_metadata jsonb DEFAULT '{}'::jsonb
)
RETURNS void
LANGUAGE sql
SECURITY DEFINER
SET search_path = ''
AS $$
    INSERT INTO public.batch_audit_log
        (batch_id, actor_id, action, entity_type, entity_id, summary, metadata)
    VALUES
        (p_batch_id, p_actor_id, p_action, p_entity_type, p_entity_id,
         left(p_summary, 500), coalesce(p_metadata, '{}'::jsonb));
$$;

REVOKE ALL ON FUNCTION app_private.write_batch_audit(uuid,uuid,text,text,uuid,text,jsonb)
    FROM PUBLIC, anon, authenticated;

CREATE OR REPLACE FUNCTION app_private.audit_batch_membership_change()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    actor uuid := auth.uid();
BEGIN
    IF TG_OP = 'INSERT' THEN
        PERFORM app_private.write_batch_audit(
            NEW.batch_id, actor,
            CASE WHEN NEW.membership_role IN ('CR','ACR') THEN 'BATCH_ROLE_ASSIGNED' ELSE 'BATCH_MEMBER_JOINED' END,
            'BATCH_MEMBERSHIP', NEW.user_id,
            CASE WHEN NEW.membership_role IN ('CR','ACR')
                 THEN NEW.membership_role || ' appointed to batch'
                 ELSE 'Student joined batch' END,
            jsonb_build_object('membershipRole', NEW.membership_role, 'status', NEW.status)
        );
        RETURN NULL;
    END IF;

    IF OLD.membership_role IS DISTINCT FROM NEW.membership_role THEN
        PERFORM app_private.write_batch_audit(
            NEW.batch_id, actor, 'BATCH_ROLE_CHANGED', 'BATCH_MEMBERSHIP', NEW.user_id,
            'Batch representative role changed',
            jsonb_build_object('oldRole', OLD.membership_role, 'newRole', NEW.membership_role)
        );
    END IF;

    IF OLD.status IS DISTINCT FROM NEW.status THEN
        PERFORM app_private.write_batch_audit(
            NEW.batch_id, actor, 'BATCH_MEMBERSHIP_STATUS_CHANGED', 'BATCH_MEMBERSHIP', NEW.user_id,
            'Batch membership status changed',
            jsonb_build_object('oldStatus', OLD.status, 'newStatus', NEW.status)
        );
    END IF;
    RETURN NULL;
END;
$$;

CREATE OR REPLACE FUNCTION app_private.audit_batch_announcement_change()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    actor uuid := auth.uid();
BEGIN
    IF TG_OP = 'INSERT' THEN
        PERFORM app_private.write_batch_audit(
            NEW.batch_id, actor,
            CASE WHEN NEW.status = 'PUBLISHED' THEN 'ANNOUNCEMENT_PUBLISHED' ELSE 'ANNOUNCEMENT_CREATED' END,
            'BATCH_ANNOUNCEMENT', NEW.id,
            'Batch announcement created',
            jsonb_build_object(
                'title', NEW.title,
                'announcementType', NEW.announcement_type,
                'status', NEW.status,
                'eventDate', NEW.event_date
            )
        );
        RETURN NULL;
    ELSIF TG_OP = 'UPDATE' THEN
        IF ROW(OLD.title, OLD.announcement_type, OLD.topic, OLD.event_date, OLD.start_time,
               OLD.end_time, OLD.syllabus, OLD.details, OLD.status)
           IS DISTINCT FROM
           ROW(NEW.title, NEW.announcement_type, NEW.topic, NEW.event_date, NEW.start_time,
               NEW.end_time, NEW.syllabus, NEW.details, NEW.status) THEN
            PERFORM app_private.write_batch_audit(
                NEW.batch_id, actor, 'ANNOUNCEMENT_UPDATED', 'BATCH_ANNOUNCEMENT', NEW.id,
                'Batch announcement updated',
                jsonb_build_object(
                    'title', NEW.title,
                    'announcementType', NEW.announcement_type,
                    'status', NEW.status,
                    'eventDate', NEW.event_date
                )
            );
        END IF;
        RETURN NULL;
    ELSE
        PERFORM app_private.write_batch_audit(
            OLD.batch_id, actor, 'ANNOUNCEMENT_DELETED', 'BATCH_ANNOUNCEMENT', OLD.id,
            'Batch announcement deleted',
            jsonb_build_object('title', OLD.title, 'announcementType', OLD.announcement_type)
        );
        RETURN NULL;
    END IF;
END;
$$;

CREATE OR REPLACE FUNCTION app_private.audit_batch_course_change()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    actor uuid := auth.uid();
BEGIN
    IF TG_OP = 'INSERT' THEN
        PERFORM app_private.write_batch_audit(
            NEW.batch_id, actor, 'COURSE_ADDED', 'BATCH_COURSE', NEW.id,
            'Course added to batch',
            jsonb_build_object('courseCode', NEW.course_code, 'courseName', NEW.course_name)
        );
    ELSIF TG_OP = 'UPDATE' THEN
        IF ROW(OLD.course_code, OLD.course_name, OLD.description)
           IS DISTINCT FROM ROW(NEW.course_code, NEW.course_name, NEW.description) THEN
            PERFORM app_private.write_batch_audit(
                NEW.batch_id, actor, 'COURSE_UPDATED', 'BATCH_COURSE', NEW.id,
                'Batch course details updated',
                jsonb_build_object('courseCode', NEW.course_code, 'courseName', NEW.course_name)
            );
        END IF;
    ELSE
        PERFORM app_private.write_batch_audit(
            OLD.batch_id, actor, 'COURSE_REMOVED', 'BATCH_COURSE', OLD.id,
            'Course removed from batch',
            jsonb_build_object('courseCode', OLD.course_code, 'courseName', OLD.course_name)
        );
    END IF;
    RETURN NULL;
END;
$$;

CREATE OR REPLACE FUNCTION app_private.audit_batch_material_change()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    actor uuid := auth.uid();
BEGIN
    IF TG_OP = 'INSERT' THEN
        PERFORM app_private.write_batch_audit(
            NEW.batch_id, actor, 'MATERIAL_UPLOADED', 'BATCH_MATERIAL', NEW.id,
            'Course material uploaded',
            jsonb_build_object(
                'title', NEW.title,
                'category', NEW.category,
                'fileSizeBytes', NEW.file_size_bytes,
                'courseId', NEW.course_id
            )
        );
    ELSE
        PERFORM app_private.write_batch_audit(
            OLD.batch_id, actor, 'MATERIAL_REMOVED', 'BATCH_MATERIAL', OLD.id,
            'Course material removed',
            jsonb_build_object('title', OLD.title, 'category', OLD.category, 'courseId', OLD.course_id)
        );
    END IF;
    RETURN NULL;
END;
$$;

CREATE OR REPLACE FUNCTION app_private.audit_study_group_change()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    actor uuid := auth.uid();
BEGIN
    IF TG_OP = 'INSERT' THEN
        PERFORM app_private.write_batch_audit(
            NEW.batch_id, actor, 'STUDY_GROUP_CREATED', 'STUDY_GROUP', NEW.id,
            'Study group created',
            jsonb_build_object('name', NEW.name, 'groupType', NEW.group_type, 'visibility', NEW.visibility)
        );
    ELSIF TG_OP = 'UPDATE' THEN
        IF ROW(OLD.name, OLD.description, OLD.group_type, OLD.visibility)
           IS DISTINCT FROM ROW(NEW.name, NEW.description, NEW.group_type, NEW.visibility) THEN
            PERFORM app_private.write_batch_audit(
                NEW.batch_id, actor, 'STUDY_GROUP_UPDATED', 'STUDY_GROUP', NEW.id,
                'Study group details updated',
                jsonb_build_object('name', NEW.name, 'groupType', NEW.group_type, 'visibility', NEW.visibility)
            );
        END IF;
    ELSE
        PERFORM app_private.write_batch_audit(
            OLD.batch_id, actor, 'STUDY_GROUP_DELETED', 'STUDY_GROUP', OLD.id,
            'Study group deleted',
            jsonb_build_object('name', OLD.name, 'groupType', OLD.group_type, 'visibility', OLD.visibility)
        );
    END IF;
    RETURN NULL;
END;
$$;

CREATE OR REPLACE FUNCTION app_private.audit_study_group_membership_change()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        PERFORM app_private.write_batch_audit(
            NEW.batch_id, auth.uid(), 'STUDY_GROUP_MEMBER_JOINED', 'STUDY_GROUP', NEW.group_id,
            'Member joined study group',
            jsonb_build_object('memberId', NEW.user_id, 'membershipRole', NEW.membership_role)
        );
    ELSE
        PERFORM app_private.write_batch_audit(
            OLD.batch_id, auth.uid(), 'STUDY_GROUP_MEMBER_LEFT', 'STUDY_GROUP', OLD.group_id,
            'Member left study group',
            jsonb_build_object('memberId', OLD.user_id, 'membershipRole', OLD.membership_role)
        );
    END IF;
    RETURN NULL;
END;
$$;

CREATE OR REPLACE FUNCTION app_private.audit_study_group_discussion_change()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
BEGIN
    IF TG_TABLE_NAME = 'study_group_posts' THEN
        PERFORM app_private.write_batch_audit(
            NEW.batch_id, auth.uid(), 'DISCUSSION_POST_CREATED', 'STUDY_GROUP_POST', NEW.id,
            'Study group discussion post created',
            jsonb_build_object('groupId', NEW.group_id, 'authorId', NEW.author_id)
        );
    ELSE
        PERFORM app_private.write_batch_audit(
            NEW.batch_id, auth.uid(), 'DISCUSSION_COMMENT_CREATED', 'STUDY_GROUP_COMMENT', NEW.id,
            'Study group reply created',
            jsonb_build_object('groupId', NEW.group_id, 'postId', NEW.post_id, 'authorId', NEW.author_id)
        );
    END IF;
    RETURN NULL;
END;
$$;

REVOKE ALL ON FUNCTION app_private.audit_batch_membership_change() FROM PUBLIC, anon, authenticated;
REVOKE ALL ON FUNCTION app_private.audit_batch_announcement_change() FROM PUBLIC, anon, authenticated;
REVOKE ALL ON FUNCTION app_private.audit_batch_course_change() FROM PUBLIC, anon, authenticated;
REVOKE ALL ON FUNCTION app_private.audit_batch_material_change() FROM PUBLIC, anon, authenticated;
REVOKE ALL ON FUNCTION app_private.audit_study_group_change() FROM PUBLIC, anon, authenticated;
REVOKE ALL ON FUNCTION app_private.audit_study_group_membership_change() FROM PUBLIC, anon, authenticated;
REVOKE ALL ON FUNCTION app_private.audit_study_group_discussion_change() FROM PUBLIC, anon, authenticated;

CREATE TRIGGER trg_audit_batch_membership
AFTER INSERT OR UPDATE ON public.batch_memberships
FOR EACH ROW EXECUTE FUNCTION app_private.audit_batch_membership_change();

CREATE TRIGGER trg_audit_batch_announcement
AFTER INSERT OR UPDATE OR DELETE ON public.batch_announcements
FOR EACH ROW EXECUTE FUNCTION app_private.audit_batch_announcement_change();

CREATE TRIGGER trg_audit_batch_course
AFTER INSERT OR UPDATE OR DELETE ON public.batch_courses
FOR EACH ROW EXECUTE FUNCTION app_private.audit_batch_course_change();

CREATE TRIGGER trg_audit_batch_material
AFTER INSERT OR DELETE ON public.batch_materials
FOR EACH ROW EXECUTE FUNCTION app_private.audit_batch_material_change();

CREATE TRIGGER trg_audit_study_group
AFTER INSERT OR UPDATE OR DELETE ON public.study_groups
FOR EACH ROW EXECUTE FUNCTION app_private.audit_study_group_change();

CREATE TRIGGER trg_audit_study_group_membership
AFTER INSERT OR DELETE ON public.study_group_memberships
FOR EACH ROW EXECUTE FUNCTION app_private.audit_study_group_membership_change();

CREATE TRIGGER trg_audit_study_group_posts
AFTER INSERT ON public.study_group_posts
FOR EACH ROW EXECUTE FUNCTION app_private.audit_study_group_discussion_change();

CREATE TRIGGER trg_audit_study_group_comments
AFTER INSERT ON public.study_group_comments
FOR EACH ROW EXECUTE FUNCTION app_private.audit_study_group_discussion_change();

CREATE INDEX idx_batch_audit_log_entity_created
    ON public.batch_audit_log(entity_type, entity_id, created_at DESC);
