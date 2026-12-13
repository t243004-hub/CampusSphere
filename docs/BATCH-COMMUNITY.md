# CampusSphere Batch Community

## Purpose

Batch Community is the verified semester space for one department and semester. Members can view the non-sensitive member directory, share official batch announcements, and see who currently holds CR/ACR roles.

## Membership model

Each user can be a member of multiple batches. Their role is stored per batch:

- `STUDENT`: ordinary member.
- `CR`: the single active Course Representative for that batch.
- `ACR`: Assistant Course Representative.

A member's appointment in one batch does not carry to another batch. The global profile role remains separate and is used only for `PLATFORM_ADMIN` and `DEPARTMENT_ADMIN`.

## Authorization

- Authenticated students may create a community or join one using its invite code. They enter as STUDENT.
- Active batch members can see that batch's members and announcements.
- Only an authorized platform administrator or a department administrator whose profile department matches the batch can change membership roles.
- One active CR per batch is enforced by a partial unique index.
- CR/ACR members may publish batch announcements for their own batch.
- Row-level security is enabled on all public batch tables.
- The private member profile view exposes only name and academic profile fields; it does not expose email.
- The frontend never makes appointment decisions. The backend checks the authenticated user and database policies enforce the same boundary.

## Database

Migration:
`backend/src/main/resources/db/migration/V3__batch_communities_and_roles.sql`

Tables:
`public.batch_communities`, `public.batch_memberships`, `public.batch_announcements`.

Private schema helpers:
`app_private.is_batch_member`, `app_private.is_batch_admin`, `app_private.can_manage_batch`, and `app_private.batch_member_profiles`.

## API

See [AUTH-AND-DATABASE-SETUP.md](AUTH-AND-DATABASE-SETUP.md#batch-community-and-cracr-management) for the route list and administrator setup.
