# CampusSphere authentication and PostgreSQL setup

This update adds the first real-account foundation: Supabase Auth for registration/sign-in, Spring Boot token verification, and PostgreSQL persistence for student profiles, private personal notes and tasks.

## Implemented in this milestone

- Supabase email/password registration and sign-in UI.
- Email confirmation support when Supabase requires it.
- Spring Security JWT validation against the Supabase JWKS endpoint and issuer.
- First-login student profile creation from verified JWT claims.
- PostgreSQL persistence for personal notes and personal tasks.
- Row-level security (RLS) policies keyed to the authenticated Supabase user ID.
- Private API endpoints for listing, creating, editing and deleting personal notes/tasks.
- Frontend hydration and persistence for notes/tasks when live configuration is enabled.
- Demo mode remains available while cloud configuration is blank.

## Configuration required from the project owner

### 1. Create and configure Supabase

1. Use the existing CampusSphere Supabase project (`fpglwdmceeipweehlkmy`).
2. In Authentication > Providers, enable Email.
3. Set the Site URL and redirect URLs to include `https://t243004-hub.github.io/CampusSphere/` and your local preview origin if needed.
4. Configure a reliable SMTP sender for production email verification.
5. Use an asymmetric JWT signing key (ES256 or RS256), so the backend can validate access tokens using the JWKS endpoint.

### 2. Apply the PostgreSQL migration

Flyway migrations:

- `backend/src/main/resources/db/migration/V1__student_auth_and_personal_workspace.sql`
- `backend/src/main/resources/db/migration/V2__optimize_rls_auth_uid_evaluation.sql`

The second migration optimizes auth identity evaluation in the existing RLS policies. These are Supabase-specific because it references `auth.users`, `auth.uid()` and the `authenticated` database role.

Configure the backend with the private PostgreSQL connection values described in `backend/.env.example` and [Render Deployment](RENDER-DEPLOYMENT.md). For Render, use the Supabase Session pooler values copied from the project's Connect panel. Keep the database password only on the backend host. The backend switches to the `authenticated` role with transaction-local claims for each user-scoped transaction. Do not expose the database credential to the browser.

The database connection user must be able to create the Flyway history table, tables, indexes, RLS policies and grants in the public schema. The current CampusSphere Supabase database already has the V1 schema installed, so Flyway baselines the existing non-empty schema at version 1 and applies later migrations. On a clean database, Flyway executes V1 and then V2 automatically at startup.

### 3. Configure public frontend values

Edit `frontend/js/config.js` with these values:

- `supabaseUrl`: Supabase Project URL.
- `supabaseAnonKey`: Supabase publishable/anon key (never service_role).
- `apiBaseUrl`: HTTPS base URL of the deployed Spring Boot backend, without a trailing slash.

These three values enable live authentication. If left blank, the website continues to open in demo mode.

The Supabase anon key is public by design. Security depends on JWT validation, backend authorization and PostgreSQL RLS, not hiding this key.

### 4. Deploy and configure the backend environment variables\n\nThe repository includes `backend/Dockerfile` and a root `render.yaml` Blueprint. Follow [Render Deployment](RENDER-DEPLOYMENT.md) to create the Singapore-hosted Java API and configure its private database connection.

Set these on the Java backend host:

- `SUPABASE_JWT_ISSUER`: `https://YOUR_PROJECT_REF.supabase.co/auth/v1`
- `SUPABASE_JWKS_URI`: `https://YOUR_PROJECT_REF.supabase.co/auth/v1/.well-known/jwks.json`
- `DATABASE_URL`: JDBC PostgreSQL URL from Supabase connection settings.
- `DATABASE_USERNAME`
- `DATABASE_PASSWORD`
- `CORS_ALLOWED_ORIGINS`: include `https://t243004-hub.github.io` plus any local development origins.

Use HTTPS for the backend and TLS for PostgreSQL.

### 5. Run the backend locally

Backend requirements: JDK 26 and Maven.

From the `backend` directory, configure the environment variables and run:

```powershell
mvn spring-boot:run
```

Health endpoint:

`GET http://localhost:8080/api/health`

Authenticated endpoints:

- `GET /api/auth/me`
- `GET /api/notes`
- `POST /api/notes`
- `PUT /api/notes/{id}`
- `DELETE /api/notes/{id}`
- `GET /api/tasks`
- `POST /api/tasks`
- `PUT /api/tasks/{id}`
- `DELETE /api/tasks/{id}`

Send the Supabase access token as `Authorization: Bearer <access_token>`.

## Important security boundaries

- The frontend role selector is a demo-only control. It is hidden after a live account signs in.
- New accounts receive the database default role `STUDENT`. Registration metadata cannot assign CR, ACR or administrator privileges.
- CR/ACR appointments, batch membership, course-specific permissions, shared announcements and cloud file uploads are later milestones.
- Student ID, department and semester submitted during registration are unverified profile metadata until a university administrator validates them.
- Existing sample courses and announcements remain demo data.
- Do not use real student records until the backend is deployed, Supabase is configured, and authentication/RLS tests have passed.

## Signing-key compatibility

This implementation uses the Supabase JWKS endpoint and trusts ES256 and RS256 access-token signatures. ES256 is Supabase's recommended asymmetric signing algorithm; RS256 remains supported for projects using RSA keys. The decoder also validates the issuer, expiry and `authenticated` audience. Projects still using a legacy symmetric HS256 signing secret need to migrate to an asymmetric signing key before this backend can validate their tokens.
