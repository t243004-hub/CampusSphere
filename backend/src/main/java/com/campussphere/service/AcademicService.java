package com.campussphere.service;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import com.campussphere.config.RlsContext;
import com.campussphere.model.AcademicModels.AcademicCommunityRequest;
import com.campussphere.model.AcademicModels.CourseEnrollmentRequest;
import com.campussphere.model.AcademicModels.CourseRequest;
import com.campussphere.model.AcademicModels.DepartmentAdministratorRequest;
import com.campussphere.model.AcademicModels.DepartmentRequest;
import com.campussphere.model.AcademicModels.OfferingRequest;
import com.campussphere.model.AcademicModels.ProgramRequest;
import com.campussphere.model.AcademicModels.TermRequest;
import com.campussphere.model.AcademicModels.UniversityRequest;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AcademicService {
    private static final String INVITE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final JdbcTemplate jdbc;
    private final RlsContext rlsContext;

    public AcademicService(JdbcTemplate jdbc, RlsContext rlsContext) {
        this.jdbc = jdbc;
        this.rlsContext = rlsContext;
    }

    @Transactional
    public List<Map<String, Object>> universities(Jwt jwt) {
        prepare(jwt);
        return jdbc.queryForList("""
                SELECT id, name, slug, country_code AS "countryCode",
                       is_active AS "isActive", created_at AS "createdAt"
                FROM public.academic_universities
                ORDER BY name
                """);
    }

    @Transactional
    public Map<String, Object> createUniversity(Jwt jwt, UniversityRequest request) {
        UUID actor = prepare(jwt);
        requirePlatformAdmin();
        String slug = request.slug().trim().toLowerCase(Locale.ROOT);
        String country = request.countryCode() == null || request.countryCode().isBlank()
                ? "BD" : request.countryCode().trim().toUpperCase(Locale.ROOT);
        if (country.length() != 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Country code must contain two letters.");
        }
        try {
            UUID id = jdbc.queryForObject("""
                    INSERT INTO public.academic_universities (name, slug, country_code, created_by)
                    VALUES (?, ?, ?, ?)
                    RETURNING id
                    """, UUID.class, request.name().trim(), slug, country, actor);
            return universityById(id);
        } catch (DataIntegrityViolationException exception) {
            throw conflict("A university with this slug already exists or the details are invalid.");
        }
    }

    @Transactional
    public List<Map<String, Object>> departments(Jwt jwt, UUID universityId) {
        prepare(jwt);
        String sql = """
                SELECT d.id, d.university_id AS "universityId",
                       u.name AS "universityName", d.code, d.name, d.description,
                       d.is_active AS "isActive", d.created_at AS "createdAt"
                FROM public.academic_departments d
                JOIN public.academic_universities u ON u.id = d.university_id
                WHERE (CAST(? AS uuid) IS NULL OR d.university_id = ?)
                ORDER BY u.name, d.name
                """;
        return jdbc.queryForList(sql, universityId, universityId);
    }

    @Transactional
    public Map<String, Object> createDepartment(Jwt jwt, DepartmentRequest request) {
        UUID actor = prepare(jwt);
        requirePlatformAdmin();
        try {
            UUID id = jdbc.queryForObject("""
                    INSERT INTO public.academic_departments
                        (university_id, code, name, description, created_by)
                    VALUES (?, ?, ?, ?, ?)
                    RETURNING id
                    """, UUID.class, request.universityId(), request.code().trim().toUpperCase(Locale.ROOT),
                    request.name().trim(), safe(request.description()), actor);
            return departmentById(id);
        } catch (DataIntegrityViolationException exception) {
            throw conflict("The university was not found or this department code already exists.");
        }
    }

    @Transactional
    public List<Map<String, Object>> departmentAdministrators(Jwt jwt, UUID departmentId) {
        prepare(jwt);
        requirePlatformAdmin();
        return jdbc.queryForList("""
                SELECT ada.id, ada.department_id AS "departmentId", ada.user_id AS "userId",
                       sp.full_name AS "fullName", sp.email, ada.created_at AS "assignedAt"
                FROM public.academic_department_admins ada
                JOIN public.student_profiles sp ON sp.id = ada.user_id
                WHERE ada.department_id = ? AND ada.is_active = true
                ORDER BY sp.full_name
                """, departmentId);
    }

    @Transactional
    public void assignDepartmentAdministrator(Jwt jwt, UUID departmentId,
                                              DepartmentAdministratorRequest request) {
        prepare(jwt);
        requirePlatformAdmin();
        try {
            jdbc.queryForObject(
                    "SELECT app_private.assign_academic_department_admin(?, ?)",
                    Boolean.class, departmentId, request.userId());
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The department or target account is invalid for administrator assignment.");
        }
    }

    @Transactional
    public void revokeDepartmentAdministrator(Jwt jwt, UUID departmentId, UUID userId) {
        prepare(jwt);
        requirePlatformAdmin();
        jdbc.queryForObject(
                "SELECT app_private.revoke_academic_department_admin(?, ?)",
                Object.class, departmentId, userId);
    }

    @Transactional
    public List<Map<String, Object>> programs(Jwt jwt, UUID departmentId) {
        prepare(jwt);
        return jdbc.queryForList("""
                SELECT id, department_id AS "departmentId", code, name,
                       degree_level AS "degreeLevel",
                       duration_semesters AS "durationSemesters",
                       is_active AS "isActive"
                FROM public.academic_programs
                WHERE department_id = ?
                ORDER BY name
                """, departmentId);
    }

    @Transactional
    public Map<String, Object> createProgram(Jwt jwt, ProgramRequest request) {
        UUID actor = prepare(jwt);
        requireDepartmentAdmin(request.departmentId());
        try {
            UUID id = jdbc.queryForObject("""
                    INSERT INTO public.academic_programs
                        (department_id, code, name, degree_level, duration_semesters, created_by)
                    VALUES (?, ?, ?, ?, ?, ?)
                    RETURNING id
                    """, UUID.class, request.departmentId(),
                    request.code().trim().toUpperCase(Locale.ROOT), request.name().trim(),
                    request.degreeLevel().trim().toUpperCase(Locale.ROOT),
                    request.durationSemesters(), actor);
            return jdbc.queryForMap("""
                    SELECT id, department_id AS "departmentId", code, name,
                           degree_level AS "degreeLevel",
                           duration_semesters AS "durationSemesters",
                           is_active AS "isActive"
                    FROM public.academic_programs WHERE id = ?
                    """, id);
        } catch (DataIntegrityViolationException exception) {
            throw conflict("Program code already exists or the program details are invalid.");
        }
    }

    @Transactional
    public List<Map<String, Object>> terms(Jwt jwt, UUID departmentId) {
        prepare(jwt);
        return jdbc.queryForList("""
                SELECT t.id, t.department_id AS "departmentId", t.program_id AS "programId",
                       p.name AS "programName", t.academic_year AS "academicYear",
                       t.term_name AS "termName", t.semester_number AS "semesterNumber",
                       t.starts_on AS "startsOn", t.ends_on AS "endsOn",
                       t.status, t.is_active AS "isActive"
                FROM public.academic_terms t
                LEFT JOIN public.academic_programs p ON p.id = t.program_id
                WHERE t.department_id = ?
                ORDER BY t.academic_year DESC, t.semester_number NULLS LAST, t.term_name
                """, departmentId);
    }

    @Transactional
    public Map<String, Object> createTerm(Jwt jwt, TermRequest request) {
        UUID actor = prepare(jwt);
        requireDepartmentAdmin(request.departmentId());
        validateDateRange(request.startsOn(), request.endsOn());
        try {
            UUID id = jdbc.queryForObject("""
                    INSERT INTO public.academic_terms
                        (department_id, program_id, academic_year, term_name,
                         semester_number, starts_on, ends_on, status, created_by)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                    RETURNING id
                    """, UUID.class, request.departmentId(), request.programId(),
                    request.academicYear().trim(), request.termName().trim(),
                    request.semesterNumber(), request.startsOn(), request.endsOn(),
                    request.status().trim().toUpperCase(Locale.ROOT), actor);
            return termById(id);
        } catch (DataIntegrityViolationException exception) {
            throw conflict("Term details are invalid, the program is in another department, or this term already exists.");
        }
    }

    @Transactional
    public List<Map<String, Object>> courses(Jwt jwt, UUID departmentId) {
        prepare(jwt);
        return jdbc.queryForList("""
                SELECT id, department_id AS "departmentId", code, title,
                       credits, description, is_active AS "isActive"
                FROM public.academic_courses
                WHERE department_id = ?
                ORDER BY code
                """, departmentId);
    }

    @Transactional
    public Map<String, Object> createCourse(Jwt jwt, CourseRequest request) {
        UUID actor = prepare(jwt);
        requireDepartmentAdmin(request.departmentId());
        try {
            UUID id = jdbc.queryForObject("""
                    INSERT INTO public.academic_courses
                        (department_id, code, title, credits, description, created_by)
                    VALUES (?, ?, ?, ?, ?, ?)
                    RETURNING id
                    """, UUID.class, request.departmentId(),
                    request.code().trim().toUpperCase(Locale.ROOT), request.title().trim(),
                    request.credits(), safe(request.description()), actor);
            return courseById(id);
        } catch (DataIntegrityViolationException exception) {
            throw conflict("Course code already exists or the course details are invalid.");
        }
    }

    @Transactional
    public List<Map<String, Object>> offerings(Jwt jwt, UUID termId) {
        prepare(jwt);
        return jdbc.queryForList("""
                SELECT offering.id, offering.department_id AS "departmentId",
                       offering.academic_term_id AS "academicTermId",
                       offering.course_id AS "courseId", course.code AS "courseCode",
                       course.title AS "courseTitle", course.credits,
                       offering.section_code AS "sectionCode",
                       offering.instructor_name AS "instructorName",
                       offering.capacity, offering.is_active AS "isActive"
                FROM public.academic_course_offerings offering
                JOIN public.academic_courses course ON course.id = offering.course_id
                WHERE offering.academic_term_id = ?
                ORDER BY course.code, offering.section_code
                """, termId);
    }

    @Transactional
    public Map<String, Object> createOffering(Jwt jwt, OfferingRequest request) {
        UUID actor = prepare(jwt);
        UUID termDepartment = jdbc.query("""
                SELECT department_id FROM public.academic_terms
                WHERE id = ? AND is_active = true
                """, rs -> rs.next() ? rs.getObject("department_id", UUID.class) : null,
                request.academicTermId());
        if (termDepartment == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Academic term not found or inactive.");
        }
        UUID courseDepartment = jdbc.query("""
                SELECT department_id FROM public.academic_courses
                WHERE id = ? AND is_active = true
                """, rs -> rs.next() ? rs.getObject("department_id", UUID.class) : null,
                request.courseId());
        if (courseDepartment == null || !termDepartment.equals(courseDepartment)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The selected course must belong to the same department as the academic term.");
        }
        requireDepartmentAdmin(termDepartment);
        try {
            UUID id = jdbc.queryForObject("""
                    INSERT INTO public.academic_course_offerings
                        (department_id, academic_term_id, course_id, section_code,
                         instructor_name, capacity, created_by)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    RETURNING id
                    """, UUID.class, termDepartment, request.academicTermId(), request.courseId(),
                    request.sectionCode().trim().toUpperCase(Locale.ROOT),
                    safe(request.instructorName()), request.capacity(), actor);
            syncCatalogueCourseToOfficialBatches(request.academicTermId(), request.courseId(), actor);
            return offeringById(id);
        } catch (DataIntegrityViolationException exception) {
            throw conflict("Course offering already exists or the offering details are invalid.");
        }
    }

    @Transactional
    public Map<String, Object> createOfficialCommunity(Jwt jwt, UUID termId,
                                                       AcademicCommunityRequest request) {
        UUID actor = prepare(jwt);
        Map<String, Object> term;
        try {
            term = jdbc.queryForMap("""
                    SELECT t.department_id AS "departmentId", t.program_id AS "programId",
                           t.term_name AS "termName", t.academic_year AS "academicYear",
                           d.code AS "departmentCode", d.name AS "departmentName"
                    FROM public.academic_terms t
                    JOIN public.academic_departments d ON d.id = t.department_id
                    WHERE t.id = ? AND t.is_active = true
                    """, termId);
        } catch (org.springframework.dao.EmptyResultDataAccessException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Academic term not found or inactive.");
        }
        UUID departmentId = (UUID) term.get("departmentId");
        requireDepartmentAdmin(departmentId);
        if (Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM public.batch_communities
                               WHERE academic_term_id = ? AND is_official = true)
                """, Boolean.class, termId))) {
            throw conflict("An official batch community already exists for this academic term.");
        }

        String inviteCode = newInviteCode();
        UUID batchId;
        try {
            batchId = jdbc.queryForObject("""
                    INSERT INTO public.batch_communities
                        (name, department, semester, description, invite_code,
                         created_by, academic_department_id, academic_program_id,
                         academic_term_id, is_official)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, true)
                    RETURNING id
                    """, UUID.class, request.name().trim(),
                    term.get("departmentCode").toString(),
                    term.get("termName").toString() + " · " + term.get("academicYear").toString(),
                    safe(request.description()), inviteCode, actor, departmentId,
                    term.get("programId"), termId);
            jdbc.update("""
                    INSERT INTO public.batch_memberships
                        (batch_id, user_id, membership_role, status)
                    VALUES (?, ?, 'STUDENT', 'ACTIVE')
                    """, batchId, actor);
            syncAllCatalogueCoursesToOfficialBatch(batchId, termId, actor);
        } catch (DataIntegrityViolationException exception) {
            throw conflict("Could not create the official batch community. Check for an existing community for this term.");
        }

        return jdbc.queryForMap("""
                SELECT bc.id, bc.name, bc.department, bc.semester, bc.description,
                       bc.invite_code AS "inviteCode", bc.is_official AS "isOfficial",
                       bc.academic_department_id AS "academicDepartmentId",
                       bc.academic_term_id AS "academicTermId",
                       (SELECT count(*)::int FROM public.batch_memberships bm
                        WHERE bm.batch_id = bc.id AND bm.status = 'ACTIVE') AS "memberCount"
                FROM public.batch_communities bc WHERE bc.id = ?
                """, batchId);
    }

    @Transactional
    public Map<String, Object> enroll(Jwt jwt, UUID offeringId, CourseEnrollmentRequest request) {
        UUID actor = prepare(jwt);
        UUID enrollmentId = jdbc.queryForObject(
                "SELECT app_private.enroll_academic_course(?, ?)",
                UUID.class, offeringId, request.batchId());
        return jdbc.queryForMap("""
                SELECT e.id, e.course_offering_id AS "courseOfferingId",
                       e.batch_id AS "batchId", e.user_id AS "userId",
                       e.status, e.enrolled_at AS "enrolledAt",
                       course.code AS "courseCode", course.title AS "courseTitle",
                       offering.section_code AS "sectionCode",
                       term.term_name AS "termName", term.academic_year AS "academicYear"
                FROM public.academic_course_enrollments e
                JOIN public.academic_course_offerings offering ON offering.id = e.course_offering_id
                JOIN public.academic_courses course ON course.id = offering.course_id
                JOIN public.academic_terms term ON term.id = offering.academic_term_id
                WHERE e.id = ? AND e.user_id = ?
                """, enrollmentId, actor);
    }

    @Transactional
    public void dropEnrollment(Jwt jwt, UUID offeringId) {
        prepare(jwt);
        jdbc.queryForObject("SELECT app_private.drop_academic_course(?)", Boolean.class, offeringId);
    }

    @Transactional
    public List<Map<String, Object>> myEnrollments(Jwt jwt) {
        UUID actor = prepare(jwt);
        return jdbc.queryForList("""
                SELECT e.id, e.course_offering_id AS "courseOfferingId",
                       e.batch_id AS "batchId", bc.name AS "batchName",
                       e.status, e.enrolled_at AS "enrolledAt",
                       course.code AS "courseCode", course.title AS "courseTitle",
                       offering.section_code AS "sectionCode",
                       offering.instructor_name AS "instructorName",
                       term.term_name AS "termName", term.academic_year AS "academicYear"
                FROM public.academic_course_enrollments e
                JOIN public.batch_communities bc ON bc.id = e.batch_id
                JOIN public.academic_course_offerings offering ON offering.id = e.course_offering_id
                JOIN public.academic_courses course ON course.id = offering.course_id
                JOIN public.academic_terms term ON term.id = offering.academic_term_id
                WHERE e.user_id = ? AND e.status = 'ACTIVE'
                ORDER BY term.academic_year DESC, course.code
                """, actor);
    }

    private void syncCatalogueCourseToOfficialBatches(UUID termId, UUID courseId, UUID actor) {
        jdbc.update("""
                INSERT INTO public.batch_courses
                    (batch_id, course_code, course_name, description, created_by, catalogue_course_id)
                SELECT bc.id, course.code, course.title, course.description, ?, course.id
                FROM public.batch_communities bc
                JOIN public.academic_course_offerings offering
                  ON offering.academic_term_id = bc.academic_term_id
                 AND offering.course_id = ?
                JOIN public.academic_courses course ON course.id = offering.course_id
                WHERE bc.academic_term_id = ?
                  AND bc.is_official = true
                ON CONFLICT (batch_id, course_code)
                DO UPDATE SET
                    course_name = EXCLUDED.course_name,
                    catalogue_course_id = EXCLUDED.catalogue_course_id,
                    updated_at = now()
                """, actor, courseId, termId);
    }

    private void syncAllCatalogueCoursesToOfficialBatch(UUID batchId, UUID termId, UUID actor) {
        jdbc.update("""
                INSERT INTO public.batch_courses
                    (batch_id, course_code, course_name, description, created_by, catalogue_course_id)
                SELECT ?, course.code, course.title, course.description, ?, course.id
                FROM public.academic_course_offerings offering
                JOIN public.academic_courses course ON course.id = offering.course_id
                WHERE offering.academic_term_id = ? AND offering.is_active = true
                ON CONFLICT (batch_id, course_code)
                DO UPDATE SET
                    course_name = EXCLUDED.course_name,
                    catalogue_course_id = EXCLUDED.catalogue_course_id,
                    updated_at = now()
                """, batchId, actor, termId);
    }

    private UUID prepare(Jwt jwt) {
        try {
            UUID actor = rlsContext.userIdFromSubject(jwt.getSubject());
            rlsContext.apply(actor);
            return actor;
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, exception.getMessage());
        }
    }

    private void requirePlatformAdmin() {
        Boolean allowed = jdbc.queryForObject(
                "SELECT app_private.is_academic_platform_admin()", Boolean.class);
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only an authorised platform administrator can manage universities and department assignments.");
        }
    }

    private void requireDepartmentAdmin(UUID departmentId) {
        Boolean allowed = jdbc.queryForObject(
                "SELECT app_private.can_manage_academic_department(?)", Boolean.class, departmentId);
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only a platform administrator or the assigned administrator of this department can manage its academic catalogue.");
        }
    }

    private Map<String, Object> universityById(UUID id) {
        return jdbc.queryForMap("""
                SELECT id, name, slug, country_code AS "countryCode",
                       is_active AS "isActive", created_at AS "createdAt"
                FROM public.academic_universities WHERE id = ?
                """, id);
    }

    private Map<String, Object> departmentById(UUID id) {
        return jdbc.queryForMap("""
                SELECT d.id, d.university_id AS "universityId",
                       u.name AS "universityName", d.code, d.name, d.description,
                       d.is_active AS "isActive", d.created_at AS "createdAt"
                FROM public.academic_departments d
                JOIN public.academic_universities u ON u.id = d.university_id
                WHERE d.id = ?
                """, id);
    }

    private Map<String, Object> termById(UUID id) {
        return jdbc.queryForMap("""
                SELECT id, department_id AS "departmentId", program_id AS "programId",
                       academic_year AS "academicYear", term_name AS "termName",
                       semester_number AS "semesterNumber", starts_on AS "startsOn",
                       ends_on AS "endsOn", status, is_active AS "isActive"
                FROM public.academic_terms WHERE id = ?
                """, id);
    }

    private Map<String, Object> courseById(UUID id) {
        return jdbc.queryForMap("""
                SELECT id, department_id AS "departmentId", code, title, credits,
                       description, is_active AS "isActive"
                FROM public.academic_courses WHERE id = ?
                """, id);
    }

    private Map<String, Object> offeringById(UUID id) {
        return jdbc.queryForMap("""
                SELECT id, department_id AS "departmentId",
                       academic_term_id AS "academicTermId", course_id AS "courseId",
                       section_code AS "sectionCode", instructor_name AS "instructorName",
                       capacity, is_active AS "isActive"
                FROM public.academic_course_offerings WHERE id = ?
                """, id);
    }

    private void validateDateRange(LocalDate start, LocalDate end) {
        if (start != null && end != null && end.isBefore(start)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The academic term end date must be on or after its start date.");
        }
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private static String newInviteCode() {
        StringBuilder code = new StringBuilder(10);
        for (int i = 0; i < 10; i++) {
            code.append(INVITE_ALPHABET.charAt(RANDOM.nextInt(INVITE_ALPHABET.length())));
        }
        return code.toString();
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
