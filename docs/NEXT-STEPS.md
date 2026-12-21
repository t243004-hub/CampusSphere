# CampusSphere — Release Roadmap

## Deployed foundation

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

## Current production release

The catalogue and personal file features are in production. Flyway V10–V12 are installed successfully; the Render service is live on commit 429b90f. The private `batch-materials` and `personal-files` buckets are verified private, with their respective file limits and owner/batch access policies.

PR #20 delivered the My Files workflow: authenticated upload/list/delete, short-lived signed downloads, and backend metadata registration. The 25 MiB per-file limit is enforced. Aggregate storage quotas are not implemented yet.

## Remaining release work

1. Establish the first PLATFORM_ADMIN through a university-approved process and populate verified institution/course data.
2. Add study-group attachments, file moderation and content moderation controls.
3. Add aggregate personal-storage quota accounting and administration.
4. Add announcement edit/cancel and personal calendar management.
5. Configure Google Drive OAuth and Telegram integrations only after credentials and account-linking approval are available.
6. Complete multi-account end-to-end, mobile, accessibility and security testing.
7. Enable Supabase leaked-password protection and review the remaining security advisories.
8. Run a controlled student pilot before general launch.

## Release rules

- Never promote a student to PLATFORM_ADMIN or DEPARTMENT_ADMIN automatically.
- Never invent official university, department, course or academic-term records.
- Keep service-role keys, database credentials, bot tokens and OAuth secrets out of browser code and Git.
- Apply schema changes through forward Flyway migrations only.
- Do not call a feature live until the migration, backend deployment and frontend release have been checked.
