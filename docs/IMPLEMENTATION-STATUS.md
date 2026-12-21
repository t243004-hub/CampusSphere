# CampusSphere implementation status

Updated: December 21, 2026

## Live production release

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
| Personal cloud files | Live | Private owner-scoped Storage, 25 MiB per file, signed downloads and delete; aggregate quotas are not implemented |
| Google Drive | Not configured | OAuth connection and authorised account linking are not configured |
| Telegram | Not configured | Bot account linking and delivery are not configured |

## Academic catalogue — LIVE (V10 and V12)

The academic catalogue is deployed to production. Flyway V10 adds university, department, program, term, course, offering and course-enrollment records, links official batch communities to academic terms, and enables department-scoped administration. V12 hardens administrator assignments so free-text registration fields cannot grant privileges.

Planned in V10:
- University and department records.
- Department-scoped administrator assignments.
- Academic programs and academic terms.
- Catalogue courses, course offerings and student enrollment.
- Official batch communities linked to an academic term.
- Synchronization of catalogue offerings into the existing batch course/material workspace.
- Capacity-aware enrollment and retained dropped-enrollment history.
- Safe self-service display-name updates; student ID, department, semester and roles remain administrator-controlled.
- Student and administrator academic catalogue screens.

V10, V11 and V12 are installed in production and verified successful in Flyway after the Render deployment.

## Verified production security

- V5 corrected the private Storage path helper; Storage access was tested with a normal student in a rollback-only transaction.
- V6 creates personal notifications with RLS; a two-account transaction test confirmed only the recipient can read and mark their notification.
- V6 revokes direct client privileges on `public.flyway_schema_history`. RLS remains disabled on that metadata table, with direct client privileges revoked.
- V7 revokes direct client EXECUTE on the notification trigger helper.
- V8 study groups enforce active batch membership, invite-only visibility and membership revocation. Rollback-only production tests confirmed discussion access is lost after batch departure.
- V9 administrator audit records are readable only through an RLS policy checking batch-admin authority; anonymous and direct client write privileges are denied.
- V10–V12 production policies were checked directly: new public tables have RLS, anonymous reads are denied, student enrollment writes use guarded database functions, and department administrator writes are restricted to platform-admin-checked functions.

## Release blockers / governance

- Student ID, department and semester values supplied during sign-up are unverified registration details; they cannot be edited through the student profile and do not confer privileges. Department-admin rights require an explicit platform-approved department mapping.
- No university directory, department list, approved course catalogue or academic-term records have been fabricated. They must be entered by an authorised institution administrator.
- A trusted PLATFORM_ADMIN must be established through the university-approved onboarding process before department administrators can be assigned. The application must not promote ordinary students automatically.
- Supabase Auth leaked-password protection remains disabled and should be enabled in the project's Auth security settings.
- Google OAuth and Telegram bot credentials are not configured. No client secrets are stored in browser code or Git.
- Personal cloud file storage, study-group attachments, moderation tools and multi-account end-to-end accessibility testing remain additional release work.

## Latest deployment verification

- Render deployment `dep-dck897u1egvs73dr9b50` on commit `429b90faef2ff0071317a3c72ec0e0d6cde9c4ec` is `live`.
- Startup log confirmed Spring Boot started successfully and the platform reported the service live.
- Flyway V10, V11 and V12 all recorded `success=true` on December 21, 2026.
- GitHub Actions frontend syntax, Java 26 backend tests and Docker validation on main all completed successfully.
- The `personal-files` bucket is verified private with a 25 MiB limit and owner-scoped Storage RLS policies.

## Deployment endpoints

- Frontend: https://t243004-hub.github.io/CampusSphere/
- Backend: https://campussphere-api-tsbm.onrender.com/
- Repository: https://github.com/t243004-hub/CampusSphere


## Personal file storage — LIVE (V11)

PR #20 has been merged and deployed. Flyway V11 created the private `personal-files` Storage bucket and `personal_files` metadata table. Files are stored under the authenticated user's UUID path; only that account may list metadata, upload, create a 60-second signed download URL or delete its own object. The per-file limit is 25 MiB. The frontend My Files page uses the authenticated Supabase session and never stores private file metadata in browser localStorage.

 
V12 also removes direct authenticated INSERT/UPDATE/DELETE privileges on `academic_department_admins`; only the platform-administrator-checked database procedures can assign or revoke department-admin scope.
