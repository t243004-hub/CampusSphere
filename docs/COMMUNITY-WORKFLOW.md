# Official Batch / Semester Community Workflow

## Community model

Create one official community per department and academic term, such as `EEE · 5th Semester`. Students whose verified enrolment matches the community can join. The community contains shared semester announcements, staff appointments, member information and links to each course offering.

## Roles

- **CR:** lead representative for the semester community.
- **ACR:** assistant representative(s), appointed by an authorized administrator.
- **Student:** ordinary community member.
- **Department/platform administrator:** verifies membership and appointments.

The CR and ACRs share the configured community-management permissions. The live server must validate the user's active appointment on every write request; hiding a button in the frontend is not security.

## Course-wise materials

Every shared item belongs to exactly one course offering. Each course keeps its own material categories:

- Lecture Notes
- Lecture Slides
- Previous Questions
- Class Test Questions
- Lab Materials and Lab Reports
- Assignments
- Project Resources
- Books and References
- Other Resources

A resource record should include title, description, course, category, uploader, upload date, file metadata, review status and storage object key.

## One-click Save to My Notes

1. Student opens the official semester community or department library.
2. Student selects a course resource and clicks **Save to My Notes**.
3. The platform creates a personal saved-material reference linked to the shared material record.
4. The item appears in `My Notes & Saved Materials`, grouped under its course code.
5. Student can open/download it while access to the shared source remains valid, or remove the personal reference.

The default action must not duplicate the binary file. A future **Make personal copy** action may duplicate a file only when the student explicitly asks for it and storage policy allows it.

## File lifecycle

- Upload original file to private object storage.
- Validate extension, MIME type, size and access rights.
- Save metadata in PostgreSQL.
- Issue an authorized download link or stream the file after checking membership.
- Keep a stable material ID when replacing a document; retain version history in production.
- Deleting a student's saved reference must never delete the source resource.

## Local MVP behavior

The current preview stores metadata in LocalStorage and uploaded file bytes in browser IndexedDB. This is only local to one browser profile and is not shared with other students. A real deployment must use the backend, PostgreSQL, and private cloud object storage.
