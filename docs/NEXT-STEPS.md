# CampusSphere — Release Roadmap

## Deployed foundation

- Supabase authentication and Spring Boot JWT validation.
- PostgreSQL personal notes and tasks.
- Batch communities, invite codes, member directory and CR/ACR appointments.
- Course-wise shared materials, private Storage and Save to My Notes.
- Batch announcements, calendar/feed and personal notifications.
- Persistent study groups and discussions with batch-membership enforcement.
- Administrator-only batch audit trail (V9).

## Live release: university academic catalogue and personal files

PR #19 prepares:
1. Universities and departments.
2. Department-scoped administrator assignments.
3. Programs, terms, courses and course offerings.
4. Official semester communities linked to academic terms.
5. Student course enrollment with capacity validation.
6. Profile display-name updates without exposing academic or privileged fields.
7. Student/admin catalogue workspace.

The catalogue and personal file features are now in production. V10–V12 are installed by Flyway; the Render service is live on commit 429b90f. The private bucket and owner-scoped RLS policies are verified.

## Remaining release work after V10

1. Establish the first PLATFORM_ADMIN through a university-approved process and populate verified institution/course data.
2. Add study-group attachments and moderation.
3. Complete personal cloud files, quotas and safe upload/download workflows.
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


## Personal file storage (V11)

PR #20 prepares a real My Files workflow using Supabase's private Storage bucket. The frontend uploads directly with the signed-in user's Supabase session, registers metadata through the backend, downloads with short-lived signed links and deletes the object plus metadata. Database, object and backend ownership checks must all pass before production release. The migration has been dry-run together with V10 in a rolled-back transaction, not installed in production.


The V12 follow-on migration further closes direct table-write access for department-administrator assignments. It is included with the V11 private-file feature PR so the full catalogue security boundary can be deployed in sequence.
