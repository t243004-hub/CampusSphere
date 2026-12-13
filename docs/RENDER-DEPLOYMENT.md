# Deploy the CampusSphere Java API on Render

This repository includes a Render Blueprint and Dockerfile for the Spring Boot API.

## What is automated

- The service is built from `backend/Dockerfile` using Java 26.
- Render watches the repository's `main` branch and redeploys after backend changes.
- The health check uses `GET /api/health`.
- Supabase JWT issuer/JWKS settings and the GitHub Pages CORS origin are preconfigured.
- Flyway applies pending database migrations when the API starts.

## Create the Render service

1. Sign in to Render and open the [New Blueprint](https://dashboard.render.com/blueprints) flow.
2. Connect the GitHub repository `t243004-hub/CampusSphere`.
3. Select the `main` branch and let Render read the root `render.yaml`.
4. Create the `campussphere-api` service in Singapore. The Blueprint currently selects the Free plan for initial integration testing.
5. When Render asks for the unsynced environment values, enter the database connection values described below.

The default service name normally gives the API URL `https://campussphere-api.onrender.com`. Confirm the exact URL in the Render service dashboard after creation.

## Configure the Supabase PostgreSQL connection

In Supabase, open the CampusSphere project and select **Connect**. Choose the **Session pooler** connection details. Use the host, port, database, and username exactly as shown by Supabase.

Set these private values in Render:

- `DATABASE_URL`: JDBC URL in this form: `jdbc:postgresql://POOLER_HOST:5432/postgres?sslmode=require`. Replace `POOLER_HOST` with the exact Session pooler host shown in Supabase.
- `DATABASE_USERNAME`: exact Session pooler username shown by Supabase (often includes the project reference).
- `DATABASE_PASSWORD`: the database password created for this Supabase project.

Do not paste the password into GitHub, source files, or chat. Enter it only in Render's secret/environment-variable interface. If the database password is unknown, reset it in Supabase Database Settings and use the new value in Render.

The Session pooler is selected because it supports IPv4-only hosting networks. Supabase documents the Session pooler as the option to use when the direct database endpoint is not reachable over IPv6/IPv4 add-on. See [Supabase connection methods](https://supabase.com/docs/guides/database/connecting-to-postgres).

## First deployment and database setup

On application startup:

1. Spring Boot connects to Supabase PostgreSQL using TLS.
2. Flyway checks the target schema and applies pending migrations.
3. Render checks `/api/health`.
4. The API should report healthy when startup and migrations complete.

The existing CampusSphere Supabase project already has the V1 tables and row-level security policies installed. The configuration baselines a non-empty database at Flyway version 1, then applies later migrations such as `V2__optimize_rls_auth_uid_evaluation.sql`. This avoids trying to recreate the existing V1 tables. On a completely empty database, Flyway runs V1 and then later migrations in order. V3 adds batch communities, batch memberships, batch announcements and per-batch CR/ACR authorization.

The database login must be permitted to create the Flyway history table and run migrations that create or update the required public-schema tables, indexes, RLS policies, and grants. If a migration reports permission errors, inspect the Render logs before retrying.

In Supabase Authentication settings, confirm that the project's JWT signing key is asymmetric (ES256/RS256), because the API validates access tokens using the project's JWKS endpoint.

## Connect the frontend after Render is healthy

After the API is deployed, copy its HTTPS URL from Render. Update `frontend/js/config.js`:

```js
apiBaseUrl: "https://campussphere-api.onrender.com"
```

Keep the Supabase URL and publishable key already configured. Commit the API URL to `main`; GitHub Actions will publish the updated frontend to GitHub Pages.

Then set Supabase Authentication **Site URL** and allowed redirect URL to:

`https://t243004-hub.github.io/CampusSphere/`

## Free-plan limitations

Render Free is suitable for a first integration test, not dependable production use. Free web services spin down after 15 minutes without inbound traffic and can take about a minute to wake. Render may also restart free instances. A paid always-on web service starts at $7/month according to Render's current Java hosting page. For a real university launch, use an always-on plan and configure monitoring and tested database backups.

- [Render Free instance limitations](https://render.com/docs/free)
- [Render Java hosting](https://render.com/hosting/java)

## Verification checklist

- [ ] Render service is healthy at `/api/health`.
- [ ] Flyway history table records the baseline and successful pending migrations.
- [ ] Frontend `apiBaseUrl` points to the deployed API.
- [ ] Supabase Email provider is enabled.
- [ ] Supabase redirect URL includes the GitHub Pages project URL.
- [ ] Registration creates an Auth user and a student profile.
- [ ] A note and a task persist after sign-out/sign-in.
- [ ] A second account cannot read the first account's private notes or tasks.
- [ ] Batch membership is private to members and authorized administrators.
- [ ] CR/ACR appointments are made only by platform or matching department administrators.
