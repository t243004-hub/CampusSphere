# Authenticated API — MVP

All routes below require a valid Supabase access token except the health endpoint.

## Health

`GET /api/health`

## Current user

`GET /api/auth/me`

Creates a student profile row on first access. The user ID is taken from the verified JWT subject. The browser cannot submit a user ID to choose whose profile is loaded.

## Personal notes

- `GET /api/notes`
- `POST /api/notes`
- `PUT /api/notes/{uuid}`
- `DELETE /api/notes/{uuid}`

Create/update body:

```json
{
  "title": "Linear Block Codes",
  "courseCode": "ETE-3522",
  "body": "Generator matrix and parity-check matrix..."
}
```

## Personal tasks

- `GET /api/tasks`
- `POST /api/tasks`
- `PUT /api/tasks/{uuid}`
- `DELETE /api/tasks/{uuid}`

Create/update body:

```json
{
  "title": "Complete the lab report",
  "courseCode": "ETE-3523",
  "description": "Finish experiment 4.",
  "dueDate": "2026-12-18",
  "priority": "High",
  "done": false
}
```

## Security

- Spring Security validates JWT signature, issuer, time claims and the `authenticated` audience.
- User UUID is taken from the verified JWT `sub`.
- Each data transaction sets Supabase JWT claims locally and switches to the `authenticated` PostgreSQL role.
- PostgreSQL RLS restricts profiles, notes and tasks to `auth.uid()`.
- Students cannot update their own profile role through the granted database permissions.


## Notifications

- GET /api/notifications — list the signed-in user's recent batch announcements.
- PATCH /api/notifications/{uuid}/read — mark one notification as read.
- PATCH /api/notifications/read-all — mark all of the signed-in user's notifications as read.

A database trigger creates one notification for every other active batch member when a published announcement is inserted. Each user can select and update only their own read state.
