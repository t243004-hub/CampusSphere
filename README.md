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

## Academic catalogue release

The university/department/program/academic-term/course catalogue, official batch links, scoped department administrator management and capacity-checked course enrollment are being prepared in [PR #19](https://github.com/t243004-hub/CampusSphere/pull/19). Do not treat these features as live until the PR is merged, Flyway V10 is installed and the Render deployment is verified.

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

## Features still requiring configuration or additional development

- Personal cloud-file storage and file quotas.
- Google Drive OAuth and Telegram account linking.
- Study-group attachments and moderation.
- Full end-to-end, accessibility and mobile-device release testing.

The demo preview can show sample data. Authenticated live screens must use records returned by the backend and clearly distinguish any feature that is not yet enabled.


## Private personal file storage

The next personal-file release is being prepared in [PR #20](https://github.com/t243004-hub/CampusSphere/pull/20). It adds per-user private files, a 25 MB per-file limit, owner-only Storage policies, and short-lived signed download links. It must not be considered live until V11 is installed and the Render backend deployment is verified.
