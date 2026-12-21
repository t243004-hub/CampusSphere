# CampusSphere

CampusSphere is a university academic workspace and student collaboration platform. It combines semester batch communities, course materials, a personal study workspace, announcements, study groups and administrator tools.

## Live website

- Frontend: https://t243004-hub.github.io/CampusSphere/
- Backend API: https://campussphere-api-tsbm.onrender.com/
- GitHub repository: https://github.com/t243004-hub/CampusSphere

The frontend is hosted on GitHub Pages. Authenticated features use the Spring Boot API hosted on Render and Supabase Authentication/PostgreSQL.

## Live features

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

## Remaining configuration and development

- Aggregate personal-storage quota accounting and administration.
- Study-group attachments and moderation.
- Announcement editing/cancellation and personal calendar management.
- Google Drive OAuth and Telegram account linking, pending credentials and account-linking approval.
- Full multi-account end-to-end, accessibility and mobile-device release testing.
- University-approved onboarding of the first PLATFORM_ADMIN and verified institutional catalogue data.

The demo preview can show sample data. Authenticated live screens must use records returned by the backend and clearly distinguish any feature that is not yet enabled.
