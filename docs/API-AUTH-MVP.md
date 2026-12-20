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


## Study groups

- GET /api/batches/{batchId}/study-groups — list groups visible inside an active batch.
- POST /api/batches/{batchId}/study-groups — create an OPEN or INVITE_ONLY group; creator becomes OWNER.
- POST /api/study-groups/{groupId}/join — join an open group or provide an invite code for an invite-only group.
- POST /api/batches/{batchId}/study-groups/join — join a private group using its invite code, without needing the group's internal ID.
- GET /api/study-groups/{groupId}/members — list active group members.
- GET /api/study-groups/{groupId}/posts — list recent discussion posts.
- POST /api/study-groups/{groupId}/posts — publish a discussion post.
- GET/POST /api/study-groups/{groupId}/posts/{postId}/comments — read and add replies.
- POST /api/study-groups/{groupId}/leave — leave a group as a member.
- DELETE /api/study-groups/{groupId} — delete a group as its owner or a batch administrator.

All routes require a Supabase-authenticated account. Group membership also requires active membership in the group’s batch. Private groups are only disclosed to their members or when the joining request supplies the correct invite code.


## Batch audit trail

- GET /api/batches/{batchId}/audit-log?limit=50 — list recent administrative and academic changes for a batch. The limit is capped at 100 and requires PLATFORM_ADMIN or the matching DEPARTMENT_ADMIN role.

The append-only audit log is populated by database triggers for batch membership and CR/ACR role changes, announcements, batch course and material changes, study groups, group memberships, posts and comments. It stores metadata and identifiers, not announcement bodies, file contents or invite codes. Students, CRs and ACRs cannot read or modify the audit rows.
