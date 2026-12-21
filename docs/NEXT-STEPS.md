# CampusSphere — Release Roadmap

## Verified production foundation: V12

- Supabase authentication and Spring Boot JWT validation.
- PostgreSQL personal notes and tasks.
- Batch communities, invite codes, member directory and CR/ACR appointments.
- Course-wise shared materials, private Storage and Save to My Notes.
- Batch announcements, calendar/feed and personal notifications.
- Persistent study groups and discussions with batch-membership enforcement.
- Administrator-only batch audit trail (V9).
- University academic catalogue and capacity-checked enrollment (V10).
- Private personal file storage and owner-scoped metadata (V11).
- Department-admin assignment hardening (V12).

The latest confirmed production Render deployment is still commit `429b90f`, and production Flyway history is V12. Do not treat the newer main-branch features as live until the backend deployment and migration history are verified.

## Merged in main — pending production deployment

- **V13/V16 — Study-group attachments and moderation:** private `study-group-files` bucket, five 10 MiB attachments per post enforced at both the Storage upload policy and metadata API, member-only downloads, reports, moderator queue, content removal, and owner-matched Storage object checks before metadata registration.
- **V14 — Personal storage quotas:** 250 MiB per account, existing 25 MiB per-file limit, upload-boundary enforcement, quota usage endpoint and My Files progress meter.
- **Announcement management:** CR/ACR and authorised administrators can edit or cancel batch announcements; cancelled events no longer appear as upcoming calendar items.
- **V15 — Personal calendar:** owner-private events with create, edit and delete, category, date/time, location and description.

PRs #22–#27 are merged into main and passed the pull-request validation workflow. The V13–V16 migration chain also passed a rollback-only Supabase execution; production remained unchanged at V12 during that test.

## Remaining release work

1. Verify the current main-branch checks and deploy the main commit to Render; confirm the service is Live and Flyway V13, V14, V15 and V16 have succeeded.
2. Verify V13–V16 with independent student and moderator accounts, including attachment read/delete permissions, report review, quota limits and personal-event ownership.
3. Establish the first PLATFORM_ADMIN through a university-approved process; populate verified universities, departments, courses, terms and batches.
4. Complete multi-account end-to-end, mobile, accessibility and security testing.
5. Configure Google Drive OAuth and Telegram only after approved credentials and account-linking decisions are available.
6. Enable Supabase leaked-password protection. Review the Flyway metadata RLS advisory with a migration-owner-compatible access policy before changing it.
7. Run a controlled student pilot before general launch.

## Release rules

- Never promote a student to PLATFORM_ADMIN or DEPARTMENT_ADMIN automatically.
- Never invent official university, department, course or academic-term records.
- Keep service-role keys, database credentials, bot tokens and OAuth secrets out of browser code and Git.
- Apply schema changes through forward Flyway migrations only.
- Do not call a feature live until the migration, backend deployment and frontend release have been checked.
