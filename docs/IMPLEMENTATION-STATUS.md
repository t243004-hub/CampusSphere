# CampusSphere implementation status

Updated: December 21, 2026

## Live production release — V12

| Area | Status | Details |
|---|---|---|
| Responsive website | Deployed | GitHub Pages frontend |
| Supabase email/password authentication | Live | Email confirmation and session refresh |
| JWT validation and student-profile bootstrap | Live | Spring Boot validates Supabase JWTs and loads the signed-in profile |
| Personal notes and tasks | Live | Authenticated CRUD backed by PostgreSQL and RLS |
| Batch communities | Live | Join/create, invitation codes, membership directory and batch-scoped roles |
| CR/ACR appointments | Live API | Requires an authorised platform or department administrator |
| Batch announcements | Live | CR/ACR or authorised administrator publishing |
| Course-wise materials | Live | Batch courses, metadata and private Supabase Storage |
| Save to My Notes | Live | Private references to shared resources, organised by course |
| Batch feed and calendar | Live | Batch announcement and event records |
| Member notifications | Live | Trigger-generated personal notifications and per-user read state |
| Study groups | Live | Batch-scoped open/invite-only groups, posts, comments and member lists |
| Administrator audit trail | Live | Admin-only batch change history, V9 |
| Personal cloud files | Live | Private owner-scoped Storage, 25 MiB per file, signed downloads and delete |
| University academic catalogue | Live | Universities, departments, programs, terms, courses, offerings and enrollment (V10) |
| Department-admin assignment security | Live | Privileged assignments restricted to platform-admin-checked procedures (V12) |
| Google Drive | Not configured | OAuth connection and authorised account linking are not configured |
| Telegram | Not configured | Bot account linking and delivery are not configured |

## Merged in main — pending production deployment

The following changes are merged and have passed GitHub PR validation. They are not listed as live because the latest confirmed Render deployment and production Flyway history remain at V12.

| Release | Implementation | Production status |
|---|---|---|
| V13 | Private study-group attachments, member reporting, moderator queue and content removal | Awaiting Render deployment |
| V16 | Storage-level five-object-per-post cap and owner-matched object check before metadata registration | Awaiting Render deployment |
| V14 | 250 MiB per-account personal Storage quota, upload-boundary enforcement and usage meter | Awaiting Render deployment |
| No migration | Authorised batch announcement edit/cancel API and frontend controls | Awaiting Render deployment |
| V15 | Private personal calendar events with create/edit/delete | Awaiting Render deployment |

### V13 — Study-group attachments and moderation

- Private `study-group-files` bucket with member-scoped object read/upload and uploader/moderator delete access.
- Up to five attachments per post, 10 MiB each, with MIME, filename and object-path validation.
- V16 enforces the five-object cap inside the Storage upload policy and requires the actual uploader-owned Storage object before metadata can be inserted, preventing direct-Storage and metadata-only bypasses.
- Members can report posts and replies; group owners and authorised batch moderators can review reports.
- Removed posts and replies are hidden from normal discussion views.

### V14 — Personal Storage quota

- 250 MiB total personal Storage per student, in addition to the existing 25 MiB per-file limit.
- Quota checked in the private Storage upload policy and again during metadata registration.
- Usage endpoint and My Files progress meter report actual private Storage objects.

### Batch announcement management

- CR/ACR and authorised administrators can edit active batch announcements.
- Cancellation changes the status to CANCELLED; cancelled events remain labelled in the feed and are removed from upcoming calendar lists.
- Server-side `can_manage_batch` checks protect both operations.

### V15 — Personal calendar

- Each student can create, edit, list and delete private events.
- Events support category, date, optional times, location and description.
- The frontend shows personal events alongside shared batch announcements.

## Production verification and security

- V10, V11 and V12 are installed in production and verified successful in Flyway.
- The `batch-materials` and `personal-files` Storage buckets are private; the personal-file bucket has a 25 MiB per-file limit.
- The V13–V16 SQL chain passed a rollback-only execution against Supabase. Follow-up checks confirmed all test schema objects and the test bucket were rolled back; production Flyway remains at V12.
- The production audit shows RLS enabled on application data tables. Supabase still flags RLS disabled on `public.flyway_schema_history`; the current privilege audit shows no direct grants to `anon` or `authenticated`. Do not enable RLS without a migration-owner-compatible policy plan.
- Supabase Auth leaked-password protection remains disabled and should be enabled in Auth security settings.

## Governance and external dependencies

- Student ID, department and semester values supplied during sign-up are unverified registration details; they do not grant privileges.
- A trusted PLATFORM_ADMIN must be established through the university-approved onboarding process. No student is automatically promoted.
- University directory, department list, approved course catalogue and academic-term records must be entered by an authorised institution administrator.
- Google OAuth and Telegram bot credentials are not configured; no client secrets are stored in browser code or Git.

## Latest deployment verification

- Latest confirmed live Render deployment: `dep-dck897u1egvs73dr9b50`, commit `429b90faef2ff0071317a3c72ec0e0d6cde9c4ec`.
- Render service is configured to deploy from `main`, but no newer deployment is present in the deployment list as of this status update.
- Main branch contains the merged PR #22–#27 work. The main-branch validation for the V13–V15 release passed; V16 pull-request validation is the current hardening check.
- Production Flyway history remains V12; V13–V16 are not yet recorded in production.

## Deployment endpoints

- Frontend: https://t243004-hub.github.io/CampusSphere/
- Backend: https://campussphere-api-tsbm.onrender.com/
- Repository: https://github.com/t243004-hub/CampusSphere
