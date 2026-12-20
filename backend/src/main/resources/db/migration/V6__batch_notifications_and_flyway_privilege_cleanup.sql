-- User-specific notifications generated from published batch announcements.
-- Also remove unnecessary client-role privileges from Flyway's bookkeeping table.
-- Flyway migrations run as postgres (verified in the live installation history).

REVOKE ALL PRIVILEGES ON TABLE public.flyway_schema_history FROM anon, authenticated;

CREATE TABLE IF NOT EXISTS public.batch_notifications (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE CASCADE,
    batch_id uuid NOT NULL REFERENCES public.batch_communities(id) ON DELETE CASCADE,
    announcement_id uuid NOT NULL REFERENCES public.batch_announcements(id) ON DELETE CASCADE,
    title varchar(180) NOT NULL,
    body text NOT NULL DEFAULT '',
    created_at timestamptz NOT NULL DEFAULT now(),
    read_at timestamptz,
    CONSTRAINT uq_batch_notifications_user_announcement UNIQUE (user_id, announcement_id)
);

CREATE INDEX IF NOT EXISTS idx_batch_notifications_user_created
    ON public.batch_notifications(user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_batch_notifications_batch_created
    ON public.batch_notifications(batch_id, created_at DESC);

ALTER TABLE public.batch_notifications ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS batch_notifications_select_own ON public.batch_notifications;
CREATE POLICY batch_notifications_select_own
ON public.batch_notifications
FOR SELECT TO authenticated
USING (user_id = (SELECT auth.uid()));

DROP POLICY IF EXISTS batch_notifications_update_own_read_state ON public.batch_notifications;
CREATE POLICY batch_notifications_update_own_read_state
ON public.batch_notifications
FOR UPDATE TO authenticated
USING (user_id = (SELECT auth.uid()))
WITH CHECK (user_id = (SELECT auth.uid()) AND read_at IS NOT NULL);

GRANT SELECT ON public.batch_notifications TO authenticated;
GRANT UPDATE (read_at) ON public.batch_notifications TO authenticated;

CREATE OR REPLACE FUNCTION app_private.notify_batch_announcement_members()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
BEGIN
    IF NEW.status <> 'PUBLISHED' THEN
        RETURN NEW;
    END IF;

    INSERT INTO public.batch_notifications
        (user_id, batch_id, announcement_id, title, body)
    SELECT
        membership.user_id,
        NEW.batch_id,
        NEW.id,
        NEW.title,
        COALESCE(
            NULLIF(
                concat_ws(
                    ' · ',
                    NULLIF(NEW.announcement_type, ''),
                    NULLIF(NEW.topic, ''),
                    NEW.event_date::text,
                    CASE
                        WHEN NEW.start_time IS NULL THEN NULL
                        WHEN NEW.end_time IS NULL THEN NEW.start_time::text
                        ELSE NEW.start_time::text || '–' || NEW.end_time::text
                    END
                )
                || CASE WHEN NULLIF(NEW.details, '') IS NULL THEN ''
                        ELSE E'\n' || LEFT(NEW.details, 1200) END,
                ''
            ),
            'New batch announcement'
        )
    FROM public.batch_memberships membership
    WHERE membership.batch_id = NEW.batch_id
      AND membership.status = 'ACTIVE'
      AND membership.user_id <> NEW.created_by
    ON CONFLICT (user_id, announcement_id) DO NOTHING;

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_batch_announcement_notify_members ON public.batch_announcements;
CREATE TRIGGER trg_batch_announcement_notify_members
AFTER INSERT ON public.batch_announcements
FOR EACH ROW
EXECUTE FUNCTION app_private.notify_batch_announcement_members();
