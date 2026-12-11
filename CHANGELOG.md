# Changelog

## 0.3.0 — Authentication and personal data foundation

- Added Supabase email/password registration and sign-in frontend.
- Added Spring Security resource-server JWT validation using Supabase JWKS.
- Added first-login student profile bootstrap.
- Added PostgreSQL/Flyway schema for student profiles, personal notes and tasks.
- Added row-level security policies for private student records.
- Added authenticated notes and tasks CRUD API endpoints.
- Connected the dashboard notes and tasks to the API when live configuration is enabled.
- Kept browser demo mode available until cloud services are configured.
- Added setup, API, secret-handling and implementation-status documentation.

## 0.2.0 — 2026-12-11

- Added official department/semester community workspace.
- Added CR and ACR preview roles.
- Added semester staff appointment demo controls for administrators.
- Added course-separated shared resource sections.
- Added material publishing with local browser file storage for the preview.
- Added one-click Save to My Notes with per-course grouping.
- Added removal of personal saved references without deleting shared source records.
- Added download links for local preview uploads.
- Updated launch scripts and implementation documentation.

## 0.1.0 — 2026-12-10

- Initial CampusSphere student dashboard and CR announcement prototype.
