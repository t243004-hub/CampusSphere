-- Private personal calendar events. Batch announcements remain a separate, shared calendar source.
CREATE TABLE public.personal_calendar_events (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL REFERENCES public.student_profiles(id) ON DELETE CASCADE,
    title varchar(180) NOT NULL,
    description varchar(2000) NOT NULL DEFAULT '',
    event_date date NOT NULL,
    start_time time,
    end_time time,
    location varchar(180) NOT NULL DEFAULT '',
    category varchar(24) NOT NULL DEFAULT 'PERSONAL'
        CHECK (category IN ('PERSONAL', 'STUDY', 'EXAM', 'REMINDER')),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT ck_personal_calendar_time_range
        CHECK (start_time IS NULL OR end_time IS NULL OR end_time >= start_time)
);

CREATE INDEX idx_personal_calendar_user_date
    ON public.personal_calendar_events(user_id, event_date, start_time);

ALTER TABLE public.personal_calendar_events ENABLE ROW LEVEL SECURITY;

CREATE POLICY personal_calendar_events_select_owner
ON public.personal_calendar_events FOR SELECT TO authenticated
USING (user_id = (SELECT auth.uid()));

CREATE POLICY personal_calendar_events_insert_owner
ON public.personal_calendar_events FOR INSERT TO authenticated
WITH CHECK (user_id = (SELECT auth.uid()));

CREATE POLICY personal_calendar_events_update_owner
ON public.personal_calendar_events FOR UPDATE TO authenticated
USING (user_id = (SELECT auth.uid()))
WITH CHECK (user_id = (SELECT auth.uid()));

CREATE POLICY personal_calendar_events_delete_owner
ON public.personal_calendar_events FOR DELETE TO authenticated
USING (user_id = (SELECT auth.uid()));

GRANT SELECT, INSERT, UPDATE, DELETE ON public.personal_calendar_events TO authenticated;
