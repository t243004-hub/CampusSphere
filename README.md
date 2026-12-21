# CampusSphere

CampusSphere is a university academic workspace and student collaboration platform. It combines semester batch communities, course materials, a personal study workspace, announcements, study groups and administrator tools.

## Live website

- Frontend: https://t243004-hub.github.io/CampusSphere/
- Backend API: https://campussphere-api-tsbm.onrender.com/
- GitHub repository: https://github.com/t243004-hub/CampusSphere

The frontend is hosted on GitHub Pages. Authenticated features use the Spring Boot API hosted on Render and Supabase Authentication/PostgreSQL.

## Production features

The currently verified production release is V12:

- Supabase email/password authentication and JWT-backed profiles.
- Private personal notes and tasks.
- Batch communities, invite codes and membership directory.
- Batch-scoped CR/ACR roles and administrator appointments.
- Course-wise shared materials in private Supabase Storage.
- One-click Save to My Notes without duplicating the source file.
- Batch announcements, feed, academic event calendar and notifications.
- Open and invite-only study groups with member-only posts and replies.
- Administrator-only batch audit trail.
- University academic catalogue, department-scoped administration and capacity-checked course enrollment (Flyway V10–V12).
- Private personal file storage with authenticated upload, listing, signed downloads and deletion (25 MiB per file).

## Merged in main — production rollout pending

The following releases have been merged and passed GitHub validation, but are not considered live until Render deploys the current main commit and Flyway records the migrations in production:

- Study-group file attachments, member reports and moderation queue (V13), hardened by a Storage-level five-object-per-post cap and real-object registration checks (V16).
- Per-account personal storage quota of 250 MiB, enforced at the Storage upload boundary and metadata registration (V14).
- Private personal calendar events with create, edit and delete (V15).
- CR/ACR and authorised administrator editing and cancellation of batch announcements (no new migration).

See:
- [Implementation status](docs/IMPLEMENTATION-STATUS.md)
- [Data model](docs/DATA-MODEL.md)
- [Release roadmap](docs/NEXT-STEPS.md)
- [Authentication and database setup](docs/AUTH-AND-DATABASE-SETUP.md)
- [Render deployment](docs/RENDER-DEPLOYMENT.md)

## Security and governance

- Students can edit only their display name after registration. Student ID, department and semester entered at sign-up are self-declared until institutionally verified; they do not grant administrator access. Privileged roles require an authorised assignment.
- Department administrator access is scoped to explicitly assigned departments.
- Row-level security and least-privilege database grants protect private notes, batch content and files.
- A university-approved process must establish the first platform administrator. The project does not fabricate official records or promote students automatically.
- Supabase service-role keys, database passwords, Telegram bot tokens and OAuth secrets must never be stored in frontend code or Git.

## Remaining configuration and release work

- Verify production rollout of V13–V16 and exercise the new workflows with separate student and moderator accounts.
- Establish the first PLATFORM_ADMIN through a university-approved process and populate verified institutional/course data.
- Configure Google Drive OAuth and Telegram only after approved credentials and account-linking decisions are available.
- Complete multi-account end-to-end, accessibility and mobile-device testing.
- Enable Supabase leaked-password protection. Review the remaining Flyway metadata RLS advisory with a migration-owner-compatible access policy before changing it.

The demo preview can show sample data. Authenticated live screens must use records returned by the backend and clearly distinguish any feature that is not yet enabled.
