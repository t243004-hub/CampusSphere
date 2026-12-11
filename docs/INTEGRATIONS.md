# Integration Setup Notes

## Supabase
Use Supabase PostgreSQL for shared records and private Supabase Storage buckets for app-owned files. Configure database credentials and server-only storage keys exclusively in the backend environment. Use row-level ownership checks and signed URLs or backend-mediated access for private content.

Suggested initial buckets:
- student-private
- course-materials
- department-library
- profile-images

## Google Drive
Use Google OAuth 2.0. Request only the scopes required by the selected Drive workflow. Keep client secrets and refresh tokens on the backend. Do not use a personal account as an unrestricted application-wide file server. Students may link their own files; institutional shared resources should use an authorized Workspace Shared Drive where available.

## Telegram
Create a bot using Telegram BotFather. Store the bot token on the backend. Link an individual Telegram account to a CampusSphere account using a one-time expiring code or deep link. Do not add students to groups without consent. Do not place the bot token in JavaScript or public source control.

## GitHub Pages
GitHub Pages can host the static demonstration website. Do not use it as the secure authenticated frontend for production student data without a proper application hosting/authentication architecture. Keep backend API and secret-bearing operations on the server.
