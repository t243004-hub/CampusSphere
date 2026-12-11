# CampusSphere

CampusSphere is a university academic workspace and course-collaboration platform.

## Website preview

- Live frontend: https://t243004-hub.github.io/CampusSphere/
- The static frontend is deployed from `frontend/` using GitHub Pages.
- GitHub Pages does not run the Java backend.

## Project structure

- `frontend/` — responsive browser application
- `backend/` — Java 26 / Spring Boot API
- `docs/` — architecture, database, API and setup documentation
- `.github/workflows/` — GitHub Pages deployment

## Authentication and database milestone

The authentication branch introduces Supabase email/password registration, Spring Security JWT verification, PostgreSQL student profiles, and per-user notes/tasks with RLS.

The Supabase project URL and publishable key are configured in the frontend. For the remaining Java API hosting and private database setup, follow [Render Deployment](docs/RENDER-DEPLOYMENT.md) and [Authentication and Database Setup](docs/AUTH-AND-DATABASE-SETUP.md).

The frontend continues to run in demo mode until `frontend/js/config.js` contains the deployed backend URL as well. The current UI refresh improves readability, page hierarchy and form controls.

## Security

Never commit a real `.env`, database password, Supabase service_role key, Google OAuth secret or Telegram bot token. The frontend may contain only the Supabase URL and publishable/anon key. Do not use real student data until the backend and RLS policies are deployed and verified.

## Current scope

Live authentication and personal note/task persistence are the first backend milestone. Course communities, CR/ACR appointments, shared materials, one-click save references, Google Drive and Telegram still require subsequent implementation and configuration.
