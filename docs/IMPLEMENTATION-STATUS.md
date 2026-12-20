# CampusSphere implementation status

Updated: December 21, 2026

| Area | Status | Details |
|---|---|---|
| Responsive website | Deployed | GitHub Pages preview |
| Supabase email/password authentication | Implemented | Confirmation redirect targets the deployed frontend |
| JWT validation and student-profile bootstrap | Deployed | Spring Boot validates Supabase JWTs and loads the signed-in profile |
| Personal notes and tasks | Live | Authenticated CRUD backed by PostgreSQL and RLS |
| Batch communities | Live | Join/create, membership directory, invitation codes and batch-scoped roles |
| CR/ACR appointments | Live API | Requires platform administrator or matching department administrator |
| Batch announcements | Live | Published by CR/ACR or authorized administrators and persisted in PostgreSQL |
| Course-wise materials | Live | Batch courses, metadata, private Supabase Storage and per-member access policies |
| Save to My Notes | Live | Adds a private reference to the original shared material |
| Batch feed and calendar | This release | Frontend reads live batch announcement and event records |
| Member notifications | Live | Database-generated personal notifications with per-user read state; recipient-only read updates |
| Flyway metadata privileges | This release | Public client roles lose direct privileges; RLS advisory remains for owner-policy review |
| Study groups | Live | Batch-scoped open/invite-only groups, owner membership, discussion posts, comments and member lists |
| Personal cloud files | Demo | Personal file storage and quotas remain to be implemented |
| Google Drive | Not configured | Requires OAuth client and authorized Drive access |
| Telegram | Not configured | Requires bot token and secure account linking |
| University/department/course catalogue | Not implemented | Live structure is currently based on semester batch and batch course list |
| Audit trail | This release | Append-only, administrator-only records for batch role, announcement, course, material and study-group changes |\n| Administration | Partially live | CR/ACR appointments and batch audit trail are live; full university, course and enrollment management remain |
| Deployment | Live | GitHub Pages frontend and Render backend; schema changes use Flyway |

## Verified production security

- Flyway V5 is deployed and the private Storage helper has been exercised in a rollback-only database transaction.
- A normal active student can read an object path for a valid course, cannot upload, and cannot access a malformed path.
- V6 creates notifications with RLS and a database trigger; only the notification recipient can view or mark their rows read. A transaction-level two-account test confirmed the recipient can see and mark the row read while the author sees zero rows.
- V6 revokes all direct privileges on public.flyway_schema_history from anon and authenticated. The table's RLS-disabled advisory remains until a reviewed owner-only RLS policy is designed.
- V7 revokes direct EXECUTE on the notification trigger function from public client roles; the trigger remains owned by postgres.
- V8 adds RLS-protected study groups, group membership, discussion posts and comments. Membership is limited to active members of the group's batch.

## External setup and governance

- A trusted PLATFORM_ADMIN or matching DEPARTMENT_ADMIN must be established through the university-approved administrator onboarding process before CR/ACR appointments can be made. The application must not promote a student account automatically.
- Supabase Auth leaked-password protection is currently disabled and should be enabled in project Auth security settings.
- Google OAuth and Telegram bot credentials are not present. No client-side secrets will be added.