# CampusSphere — Development Roadmap

## Live foundation already deployed

- Supabase email/password authentication and Spring Security JWT validation.
- Personal notes and tasks with PostgreSQL RLS.
- Semester batch communities, invitation codes and member directory.
- Batch-scoped CR/ACR roles and protected announcement publishing.
- Course-wise batch materials, private file storage and Save to My Notes.
- Storage path validation corrected in Flyway V5.

## Current implementation wave

1. Persist per-user notifications from published batch announcements.
2. Connect the live feed and academic calendar to persisted batch announcements.
3. Remove public-client privileges from Flyway migration metadata and restrict direct execution of trigger-only SECURITY DEFINER routines.
4. Validate the API, RLS behavior and deployment through CI and live Supabase checks.

## Remaining product work

1. University, department, academic term, course offering and student enrollment catalogue.
2. Course-specific CR/ACR assignments and course-level permissions.
3. Announcement edit/cancel workflow and a dedicated personal calendar.
4. Study groups with memberships, discussions, comments and file sharing.
5. Personal cloud file storage, quotas, signed URLs and file safety scanning.
6. Administrative audit log for role appointments, announcements and moderation.
7. Personal notification preferences, delivery logs and scheduled reminders.
8. Google Drive OAuth and server-side token storage.
9. Telegram account linking and notification delivery.
10. Multi-account end-to-end tests, accessibility and responsive-device testing.

## Security and release rules

- Never promote a student to PLATFORM_ADMIN or DEPARTMENT_ADMIN automatically.
- Keep service-role keys, database credentials, Telegram tokens and OAuth secrets out of browser code and Git.
- Use a university-approved process to establish the first administrator.
- Use fictional test accounts until authorization and student-data handling have been approved.
- Apply schema changes only through forward Flyway migrations; never edit an installed migration.