# Batch course materials and Save to My Notes

## Scope

Course resources belong to a specific batch community and are organized by course. Active batch members can browse and download resources. Only the batch's appointed CR/ACR or an authorized platform/matching-department administrator can add courses and publish files.

## Student workflow

1. Open Batch Community and select the relevant batch.
2. Browse the course-wise shared materials list.
3. Download a file, or select Save to My Notes.
4. A saved resource creates one private personal_notes row using the course code from the batch course. Its source_material_id points to the shared material, so the file itself is not copied into the student's private workspace.
5. The resource appears in My Notes under Saved from communities. Removing that note removes only the private reference; it does not delete the shared file.

## CR/ACR workflow

1. Open Batch Community.
2. Add each course using its course code and name.
3. Choose Upload material, select the course and category, add a title and optional description, then upload.
4. The backend checks the batch role again before creating the material metadata.

## Storage and security

- Files are kept in the private Supabase Storage bucket batch-materials.
- Object paths use batch UUID / course UUID / upload UUID / filename.
- Storage SELECT policies permit only active batch members (and matching/platform administrators) to read files.
- Storage INSERT policies permit only users with app_private.can_manage_batch(batch_id).
- The cleanup DELETE policy is limited to the uploader's own object while they still have the batch-manager permission.
- Public tables batch_courses and batch_materials have RLS enabled and explicit authenticated grants.
- Saved references remain private under the existing personal_notes user-ownership RLS policy.
- No Supabase service-role or secret key is exposed in browser code.

## Initial file limits

The first browser upload flow supports PDF, Word, PowerPoint, Excel, PNG/JPG, text and ZIP files up to 6 MB. This uses the standard Supabase Storage upload flow. Larger files can be enabled later with resumable/TUS uploads and a separately agreed storage quota.

## Database migration

Flyway migration: V4__batch_course_materials_and_saved_notes.sql.

It creates batch_courses, batch_materials, the private storage bucket and Storage RLS policies, and adds personal_notes.source_material_id for idempotent one-click saves.


## Follow-up migration

Migration V5 fixes the Storage path-validation helper installed by V4. V5 uses unambiguous PL/pgSQL variable names for batch and course identifiers. It is intentionally a forward migration: do not edit V4 after it has been recorded in an environment's Flyway history.
