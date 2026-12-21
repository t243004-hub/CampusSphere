# CampusSphere — Data Model

This document describes the currently deployed collaboration model and the academic catalogue extension prepared in V10.

## Identity and permissions

- `student_profiles`: authenticated account identity, display name, registration-supplied student ID, department and semester (unverified until institutionally confirmed), and a server-controlled global role. These free-text fields are not used to grant privileges.
- `batch_communities`: semester/batch workspace, invite code, creator and active state.
- `batch_memberships`: per-batch STUDENT, CR or ACR role and membership state.
- `academic_department_admins` (V10): explicit department-to-administrator assignments. A department administrator is scoped to mapped departments.
- Global roles such as PLATFORM_ADMIN and DEPARTMENT_ADMIN are never writable by student self-service.

## Academic catalogue (V10 — live)

- `academic_universities`: institution name, stable slug and country code.
- `academic_departments`: department within one university.
- `academic_department_admins`: authorised administrative scope, assigned by a platform administrator.
- `academic_programs`: degree program within a department.
- `academic_terms`: academic year/term, optional program, semester number, date range and status.
- `academic_courses`: department catalogue course with code, title and credits.
- `academic_course_offerings`: a course offered in a particular academic term/section, including instructor and optional capacity.
- `academic_course_enrollments`: per-user active or dropped enrollment in a term offering.
- `batch_communities` can be marked official and linked to a department, program and academic term.
- `batch_courses.catalogue_course_id` links the existing batch collaboration course to its catalogue course. Offerings are synchronized into the official batch course workspace.

### Enrollment rules

- A student must be an active member of the official batch for the offering's department and academic term.
- The database checks the matching term and department, serializes capacity checks on the course offering, and prevents over-enrollment.
- Students can enroll or drop through authenticated API functions. Direct client write privileges on enrollment records are not granted.
- Dropped enrollment history remains in the database and can be reactivated only if capacity permits.

## Personal workspace

- `personal_notes`: private student notes, with an optional reference to a saved shared material.
- `personal_tasks`: private tasks and deadlines.
- `personal_saved_materials` / source-material references: one-click save records without duplicating the shared file.

## Batch collaboration

- `batch_courses`: courses visible to a batch.
- `batch_materials`: shared metadata and storage object references.
- `batch_announcements`: batch-level academic updates and event information.
- `batch_notifications`: personal notification records created for eligible recipients.
- `study_groups`, `study_group_memberships`, `study_group_posts`, `study_group_comments`: private or open discussion spaces inside a batch.
- `batch_audit_log`: append-only records for relevant changes to batch membership, announcements, courses, materials and study-group activity.

## Security invariants

- Public-schema tables have row-level security and narrowly scoped grants.
- Database policies and server-side services enforce the same authorisation boundaries.
- A student's self-service profile update is limited to `full_name`. Student ID, department and semester may be self-declared at registration but are not treated as verified authority; role and department-admin scope are controlled by authorised database procedures.
- Department administrators can manage only departments explicitly assigned to them. Platform administrators manage university-wide setup and administrator assignments.
- A former batch member loses access to batch materials and study-group content.
- Invite-only study groups are hidden unless the exact invite code or existing membership is validated.
- Shared file binaries remain in private object storage; PostgreSQL stores metadata and references.
- No institutional records or privileged roles are seeded without an authorised source.

Migrations V10, V11 and V12 are installed in production; the private bucket and owner-scoped RLS policies have been verified.

## Deployment discipline

- Schema changes are forward-only Flyway migrations.
- V1–V9 are installed in production. V10 is currently under CI/review and must not be treated as live until merged and deployed.


## Personal private files (V11 — live)

- `personal_files`: one metadata record per private object, with owner UUID, filename, MIME type, size, category, description and Storage path.
- Private bucket `personal-files` holds the binary object.
- Object path format: `<owner UUID>/<file UUID>/<sanitized file name>`.
- RLS allows SELECT, INSERT and DELETE only for the authenticated owner; table UPDATE is not granted.
- Storage SELECT requires a matching metadata record. Upload and deletion require the user's own UUID-scoped path.
- Downloads use a 60-second signed URL; public bucket access is disabled.
- Per-file maximum: 25 MiB.


V12 further restricts `academic_department_admins` to read-only direct table access. Assignment and revocation execute through narrowly scoped database procedures that independently verify the platform-administrator role.
