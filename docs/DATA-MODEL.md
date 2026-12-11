# Initial Data Model

This is the first-pass domain model. It is not yet a production database migration.

## Identity and university structure
- University (id, name, slug)
- Department (id, university_id, name, code)
- AcademicTerm (id, department_id, label, start_date, end_date)
- Course (id, department_id, code, title, credit, term_id)
- User (id, email, password_hash, display_name, status)
- StudentProfile (user_id, student_id, batch, department_id)
- CourseEnrollment (course_id, user_id, status)
- CourseRole (course_id, user_id, role, assigned_by)

## Personal workspace
- PersonalNote (id, owner_user_id, course_id nullable, title, body, visibility)
- Task (id, owner_user_id, course_id nullable, title, due_at, priority, status)
- PersonalCalendarEvent (id, owner_user_id, source_event_id nullable, title, start_at, end_at)
- Bookmark (id, owner_user_id, target_type, target_id)

## Course collaboration
- Announcement (id, course_id, author_user_id, type, title, body, status, published_at)
- AcademicEvent (id, course_id, announcement_id, event_type, starts_at, ends_at, location)
- CourseMaterial (id, course_id, uploader_user_id, object_key, file_name, mime_type, size_bytes, approval_status)
- Discussion (id, course_id, author_user_id, title, body)
- Comment (id, discussion_id, author_user_id, body)
- CourseMembership (course_id, user_id, joined_at, status)

## Department resources
- LibraryMaterial (id, department_id, course_id nullable, uploader_user_id, category_id, object_key, file_name, size_bytes, approval_status)
- MaterialCategory (id, department_id, name)

## Notifications and integrations
- Notification (id, user_id, type, title, body, target_type, target_id, read_at)
- TelegramConnection (user_id, telegram_user_id, linked_at, status)
- GoogleDriveConnection (user_id, encrypted_refresh_token, connected_at, status)

## Core invariants
- Private notes are owned by one student unless explicitly shared.
- Course CR permissions are scoped to a single course assignment.
- A published academic announcement creates at most one associated event.
- Updating an announcement updates its event rather than duplicating it.
- File metadata belongs in PostgreSQL; binary file contents belong in object storage or a permitted Drive location.
- Every administrative change should have an audit record.

## Official semester community (added in this build)

A semester community represents the shared official space for one department and academic term (for example, EEE · 5th Semester). All eligible students can join according to the community join policy. A community has one active CR appointment and can have multiple ACR appointments. CR and ACR permissions apply to that community and its course resource areas.

Each semester community contains or links to course offerings. Materials are always attached to a specific course offering, even when shown from the semester community page. This keeps ETE-3521 resources separate from ETE-3522 resources.

### Personal save behavior

When a student chooses **Save to My Notes**, CampusSphere creates a `personal_saved_materials` reference to the shared `academic_materials` record. It does not duplicate the PDF or slide deck. The student's saved list groups references by course. Actual file access continues to follow the original material's permission policy. A student can remove their personal reference without deleting the shared material.

### CR / ACR workflow

- Platform/department administration appoints the CR and ACRs.
- CR and ACRs can publish semester/course materials within their assigned community scope.
- Uploaded material metadata includes its course, category, uploader, timestamp and object-storage key.
- Students can view permitted material and independently save it to their own workspace.
- Staff appointments and material actions must be authorized server-side in the live backend.

The browser MVP demonstrates these interactions locally. The accompanying SQL file is a reference schema for a future hosted PostgreSQL deployment; it is not automatically applied by this preview.
