-- CampusSphere PostgreSQL reference schema
-- This is an architecture reference for the future live backend, not executed by the browser MVP.
-- Run only after review and migration planning in a dedicated development database.

CREATE TABLE universities (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  name TEXT NOT NULL,
  slug TEXT NOT NULL UNIQUE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE departments (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  university_id UUID NOT NULL REFERENCES universities(id),
  name TEXT NOT NULL,
  code TEXT NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (university_id, code)
);

CREATE TABLE user_accounts (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  email TEXT NOT NULL UNIQUE,
  password_hash TEXT NOT NULL,
  account_status TEXT NOT NULL DEFAULT 'PENDING' CHECK (account_status IN ('PENDING','ACTIVE','SUSPENDED')),
  email_verified_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE student_profiles (
  user_id UUID PRIMARY KEY REFERENCES user_accounts(id) ON DELETE CASCADE,
  university_id UUID NOT NULL REFERENCES universities(id),
  department_id UUID NOT NULL REFERENCES departments(id),
  student_number TEXT NOT NULL,
  full_name TEXT NOT NULL,
  batch_label TEXT,
  current_semester TEXT,
  avatar_object_key TEXT,
  bio TEXT,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (university_id, student_number)
);

CREATE TABLE academic_terms (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  department_id UUID NOT NULL REFERENCES departments(id),
  academic_year TEXT NOT NULL,
  semester_name TEXT NOT NULL,
  starts_on DATE,
  ends_on DATE,
  status TEXT NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('PLANNED','ACTIVE','ARCHIVED')),
  UNIQUE (department_id, academic_year, semester_name)
);

CREATE TABLE courses (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  department_id UUID NOT NULL REFERENCES departments(id),
  course_code TEXT NOT NULL,
  course_title TEXT NOT NULL,
  credit NUMERIC(3,1),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (department_id, course_code)
);

CREATE TABLE course_offerings (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  course_id UUID NOT NULL REFERENCES courses(id),
  academic_term_id UUID NOT NULL REFERENCES academic_terms(id),
  section_label TEXT NOT NULL DEFAULT 'A',
  instructor_name TEXT,
  UNIQUE (course_id, academic_term_id, section_label)
);

CREATE TABLE semester_communities (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  department_id UUID NOT NULL REFERENCES departments(id),
  academic_term_id UUID NOT NULL REFERENCES academic_terms(id),
  name TEXT NOT NULL,
  join_policy TEXT NOT NULL DEFAULT 'ENROLLED_STUDENTS' CHECK (join_policy IN ('ENROLLED_STUDENTS','APPROVAL_REQUIRED','INVITE_ONLY')),
  status TEXT NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','ARCHIVED')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (department_id, academic_term_id, name)
);

CREATE TABLE semester_memberships (
  community_id UUID NOT NULL REFERENCES semester_communities(id) ON DELETE CASCADE,
  user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
  membership_status TEXT NOT NULL DEFAULT 'ACTIVE' CHECK (membership_status IN ('PENDING','ACTIVE','LEFT','REMOVED')),
  joined_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  PRIMARY KEY (community_id, user_id)
);

CREATE TABLE course_enrollments (
  course_offering_id UUID NOT NULL REFERENCES course_offerings(id) ON DELETE CASCADE,
  user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
  enrollment_status TEXT NOT NULL DEFAULT 'ACTIVE' CHECK (enrollment_status IN ('ACTIVE','DROPPED','COMPLETED')),
  PRIMARY KEY (course_offering_id, user_id)
);

-- One CR and multiple ACRs can be appointed to an official semester community.
CREATE TABLE community_staff_assignments (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  community_id UUID NOT NULL REFERENCES semester_communities(id) ON DELETE CASCADE,
  user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
  staff_role TEXT NOT NULL CHECK (staff_role IN ('CR','ACR')),
  assigned_by UUID REFERENCES user_accounts(id),
  assigned_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  revoked_at TIMESTAMPTZ
);
CREATE UNIQUE INDEX one_active_cr_per_community
  ON community_staff_assignments(community_id)
  WHERE staff_role = 'CR' AND revoked_at IS NULL;
CREATE UNIQUE INDEX one_active_staff_role_per_member
  ON community_staff_assignments(community_id, user_id, staff_role)
  WHERE revoked_at IS NULL;

CREATE TABLE course_community_roles (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  course_offering_id UUID NOT NULL REFERENCES course_offerings(id) ON DELETE CASCADE,
  user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
  role_name TEXT NOT NULL CHECK (role_name IN ('COURSE_CR','COURSE_ACR','MEMBER')),
  assigned_by UUID REFERENCES user_accounts(id),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (course_offering_id, user_id, role_name)
);

CREATE TABLE personal_notes (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  owner_user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
  course_offering_id UUID REFERENCES course_offerings(id),
  title TEXT NOT NULL,
  body TEXT NOT NULL DEFAULT '',
  folder_name TEXT,
  is_pinned BOOLEAN NOT NULL DEFAULT false,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ
);

CREATE TABLE personal_tasks (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  owner_user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
  course_offering_id UUID REFERENCES course_offerings(id),
  title TEXT NOT NULL,
  description TEXT,
  due_at TIMESTAMPTZ,
  priority TEXT NOT NULL DEFAULT 'MEDIUM' CHECK (priority IN ('LOW','MEDIUM','HIGH')),
  task_status TEXT NOT NULL DEFAULT 'NOT_STARTED' CHECK (task_status IN ('NOT_STARTED','IN_PROGRESS','COMPLETED')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ
);

CREATE TABLE academic_announcements (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  community_id UUID REFERENCES semester_communities(id),
  course_offering_id UUID REFERENCES course_offerings(id),
  publisher_user_id UUID NOT NULL REFERENCES user_accounts(id),
  announcement_type TEXT NOT NULL CHECK (announcement_type IN ('CLASS','CLASS_TEST','MIDTERM','FINAL','ASSIGNMENT','LAB','PROJECT','GENERAL')),
  title TEXT NOT NULL,
  topic TEXT,
  reference_label TEXT,
  message TEXT,
  event_starts_at TIMESTAMPTZ,
  event_ends_at TIMESTAMPTZ,
  syllabus TEXT,
  room TEXT,
  publication_status TEXT NOT NULL DEFAULT 'PUBLISHED' CHECK (publication_status IN ('DRAFT','SCHEDULED','PUBLISHED','CANCELLED')),
  published_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  CHECK (community_id IS NOT NULL OR course_offering_id IS NOT NULL)
);

CREATE TABLE academic_events (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  announcement_id UUID UNIQUE REFERENCES academic_announcements(id) ON DELETE SET NULL,
  community_id UUID REFERENCES semester_communities(id),
  course_offering_id UUID REFERENCES course_offerings(id),
  event_type TEXT NOT NULL,
  title TEXT NOT NULL,
  starts_at TIMESTAMPTZ NOT NULL,
  ends_at TIMESTAMPTZ,
  room TEXT,
  event_status TEXT NOT NULL DEFAULT 'ACTIVE' CHECK (event_status IN ('ACTIVE','CANCELLED')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE stored_files (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  owner_user_id UUID REFERENCES user_accounts(id),
  community_id UUID REFERENCES semester_communities(id),
  course_offering_id UUID REFERENCES course_offerings(id),
  object_provider TEXT NOT NULL,
  object_bucket TEXT,
  object_key TEXT NOT NULL,
  original_file_name TEXT NOT NULL,
  mime_type TEXT,
  byte_size BIGINT NOT NULL CHECK (byte_size >= 0),
  checksum_sha256 TEXT,
  visibility TEXT NOT NULL DEFAULT 'PRIVATE' CHECK (visibility IN ('PRIVATE','COURSE_MEMBERS','COMMUNITY_MEMBERS','DEPARTMENT_MEMBERS')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (object_provider, object_bucket, object_key)
);

CREATE TABLE academic_materials (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  community_id UUID NOT NULL REFERENCES semester_communities(id),
  course_offering_id UUID NOT NULL REFERENCES course_offerings(id),
  file_id UUID REFERENCES stored_files(id),
  uploaded_by UUID NOT NULL REFERENCES user_accounts(id),
  title TEXT NOT NULL,
  description TEXT,
  material_category TEXT NOT NULL,
  approval_status TEXT NOT NULL DEFAULT 'APPROVED' CHECK (approval_status IN ('PENDING','APPROVED','REJECTED','ARCHIVED')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- A personal save is a reference to the shared material, not a duplicate file upload.
CREATE TABLE personal_saved_materials (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  owner_user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
  material_id UUID NOT NULL REFERENCES academic_materials(id) ON DELETE CASCADE,
  saved_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (owner_user_id, material_id)
);

CREATE TABLE notifications (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  recipient_user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
  announcement_id UUID REFERENCES academic_announcements(id) ON DELETE CASCADE,
  notification_type TEXT NOT NULL,
  title TEXT NOT NULL,
  message TEXT,
  read_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE external_connections (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
  provider TEXT NOT NULL CHECK (provider IN ('GOOGLE_DRIVE','TELEGRAM')),
  provider_user_id TEXT,
  encrypted_credentials BYTEA,
  connection_status TEXT NOT NULL DEFAULT 'ACTIVE' CHECK (connection_status IN ('ACTIVE','REVOKED','ERROR')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (user_id, provider)
);

CREATE TABLE audit_logs (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  actor_user_id UUID REFERENCES user_accounts(id),
  community_id UUID REFERENCES semester_communities(id),
  action TEXT NOT NULL,
  entity_type TEXT NOT NULL,
  entity_id UUID,
  details JSONB NOT NULL DEFAULT '{}'::jsonb,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_memberships_user ON semester_memberships(user_id, membership_status);
CREATE INDEX idx_enrollments_user ON course_enrollments(user_id, enrollment_status);
CREATE INDEX idx_announcements_course ON academic_announcements(course_offering_id, created_at DESC);
CREATE INDEX idx_announcements_community ON academic_announcements(community_id, created_at DESC);
CREATE INDEX idx_materials_course ON academic_materials(course_offering_id, approval_status, created_at DESC);
CREATE INDEX idx_saved_materials_owner ON personal_saved_materials(owner_user_id, saved_at DESC);
CREATE INDEX idx_notifications_recipient ON notifications(recipient_user_id, created_at DESC);
CREATE INDEX idx_tasks_owner_due ON personal_tasks(owner_user_id, due_at);
