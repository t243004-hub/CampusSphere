# CampusSphere — Development Roadmap

## Current local MVP

Implemented in this package:
- Responsive student dashboard and navigation.
- Student / CR / ACR / Admin demonstration role switcher.
- Personal profile, notes and tasks.
- Course list and course detail preview.
- Official department-semester community.
- Course-wise shared material sections.
- CR/ACR dashboard preview and sample staff appointments.
- CR/ACR material upload with browser-local file storage.
- One-click save of shared material references into personal notes, grouped by course.
- Local file download for uploaded preview files.
- Dynamic announcement wizard, preview and local publishing.
- Feed, calendar and in-app notification records.
- Department library search and course filter.
- Study-group demo creation.
- Google Drive and Telegram integration information pages.
- Light/dark theme.

## Still needed for a live multi-user service

1. Real registration, email verification, authentication and account recovery.
2. Backend authorization for student, CR, ACR, department admin and platform admin.
3. Persistent PostgreSQL repositories and database migrations applied to a hosted project.
4. Frontend API integration with the Java Spring Boot backend.
5. Private cloud file storage, file scanning/validation, quotas and download permissions.
6. Google OAuth and Drive API integration.
7. Telegram account linking and notification delivery.
8. Reliable scheduled reminders and delivery logs.
9. Backend-hosted deployment, HTTPS, domain configuration and monitoring.
10. Multi-user testing using separate real test accounts.

## Recommended implementation sequence

1. Confirm the semester-community and CR/ACR workflow in the local preview.
2. Build Java authentication and user/role management.
3. Add university, department, semester community, course offering and enrollment persistence.
4. Add CR/ACR appointment authorization.
5. Add materials metadata, private file storage and one-click personal saved-material references.
6. Add announcements, calendar events, feed and notification persistence.
7. Connect Google Drive and Telegram using server-side credentials.
8. Deploy the frontend and backend, then test with multiple students.

## Before real deployment

Use fictional test accounts and academic data first. Get the university's permission before processing official student data. Configure secrets only in backend environment variables or a secrets manager. The local preview must not be used for real passwords or sensitive records.
