-- The announcement notification routine is trigger-only. PostgreSQL grants
-- EXECUTE on newly created functions to PUBLIC by default, so remove any
-- direct invocation privilege from browser/client roles while keeping the
-- trigger's postgres-owned execution path intact.

REVOKE ALL PRIVILEGES ON FUNCTION app_private.notify_batch_announcement_members()
    FROM PUBLIC, anon, authenticated;
