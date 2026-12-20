package com.campussphere.service;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import com.campussphere.config.RlsContext;
import com.campussphere.model.BatchCourseRequest;
import com.campussphere.model.BatchCourseResponse;
import com.campussphere.model.BatchMaterialRequest;
import com.campussphere.model.BatchMaterialResponse;
import com.campussphere.model.NoteResponse;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BatchResourceService {
    private static final long MAX_FILE_SIZE = 6L * 1024L * 1024L;

    private static final Set<String> ALLOWED_CATEGORIES = Set.of(
            "Lecture Notes", "Lecture Slides", "Previous Questions", "Class Test Questions",
            "Lab Materials", "Lab Reports", "Assignments", "Project Resources",
            "Books & References", "Other Resources"
    );

    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-powerpoint",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "image/png",
            "image/jpeg",
            "text/plain",
            "application/zip",
            "application/x-zip-compressed"
    );

    private final JdbcTemplate jdbc;
    private final RlsContext rlsContext;

    public BatchResourceService(JdbcTemplate jdbc, RlsContext rlsContext) {
        this.jdbc = jdbc;
        this.rlsContext = rlsContext;
    }

    private static final RowMapper<BatchCourseResponse> COURSE_MAPPER = (rs, rowNum) ->
            new BatchCourseResponse(
                    rs.getObject("id", UUID.class),
                    rs.getObject("batch_id", UUID.class),
                    rs.getString("course_code"),
                    rs.getString("course_name"),
                    rs.getString("description"),
                    rs.getString("created_by_name"),
                    rs.getTimestamp("created_at").toInstant()
            );

    private static final RowMapper<BatchMaterialResponse> MATERIAL_MAPPER = (rs, rowNum) ->
            new BatchMaterialResponse(
                    rs.getObject("id", UUID.class),
                    rs.getObject("batch_id", UUID.class),
                    rs.getObject("course_id", UUID.class),
                    rs.getString("course_code"),
                    rs.getString("course_name"),
                    rs.getString("title"),
                    rs.getString("category"),
                    rs.getString("description"),
                    rs.getString("file_name"),
                    rs.getString("mime_type"),
                    rs.getLong("file_size_bytes"),
                    rs.getString("storage_path"),
                    rs.getString("batch_name"),
                    rs.getString("uploaded_by_name"),
                    rs.getTimestamp("created_at").toInstant(),
                    rs.getBoolean("saved_to_my_notes")
            );

    private static final RowMapper<NoteResponse> NOTE_MAPPER = (rs, rowNum) ->
            new NoteResponse(
                    rs.getObject("id", UUID.class),
                    rs.getString("title"),
                    rs.getString("course_code"),
                    rs.getString("body"),
                    rs.getTimestamp("created_at").toInstant(),
                    rs.getTimestamp("updated_at").toInstant(),
                    rs.getObject("source_material_id", UUID.class)
            );

    @Transactional
    public List<BatchCourseResponse> listCourses(Jwt jwt, UUID batchId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireBatchAccess(batchId);
        return jdbc.query("""
                SELECT c.id, c.batch_id, c.course_code, c.course_name, c.description,
                       profile.full_name AS created_by_name, c.created_at
                FROM public.batch_courses c
                LEFT JOIN app_private.batch_member_profiles profile
                       ON profile.batch_id = c.batch_id AND profile.user_id = c.created_by
                WHERE c.batch_id = ?
                ORDER BY c.course_code
                """, COURSE_MAPPER, batchId);
    }

    @Transactional
    public BatchCourseResponse createCourse(Jwt jwt, UUID batchId, BatchCourseRequest request) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireBatchManager(batchId);

        String courseCode = request.courseCode().trim().toUpperCase(Locale.ROOT);
        String courseName = request.courseName().trim();
        String description = request.description() == null ? "" : request.description().trim();

        UUID courseId;
        try {
            courseId = jdbc.queryForObject("""
                    INSERT INTO public.batch_courses
                        (batch_id, course_code, course_name, description, created_by)
                    VALUES (?, ?, ?, ?, ?)
                    RETURNING id
                    """,
                    (rs, rowNum) -> rs.getObject("id", UUID.class),
                    batchId, courseCode, courseName, description, userId);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "That course code already exists in this batch.");
        }

        return getCourse(batchId, courseId);
    }

    @Transactional
    public List<BatchMaterialResponse> listMaterials(Jwt jwt, UUID batchId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireBatchAccess(batchId);
        return jdbc.query(materialSelect() + """
                WHERE material.batch_id = ?
                ORDER BY course.course_code, material.created_at DESC
                """, MATERIAL_MAPPER, userId, batchId);
    }

    @Transactional
    public BatchMaterialResponse createMaterial(Jwt jwt, UUID batchId, BatchMaterialRequest request) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireBatchManager(batchId);
        validateMaterialRequest(batchId, request);

        Integer courseExists = jdbc.queryForObject("""
                SELECT count(*) FROM public.batch_courses
                WHERE id = ? AND batch_id = ?
                """, Integer.class, request.courseId(), batchId);
        if (courseExists == null || courseExists == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Select a course that belongs to this batch.");
        }

        UUID materialId;
        try {
            materialId = jdbc.queryForObject("""
                    INSERT INTO public.batch_materials
                        (batch_id, course_id, title, category, description, file_name,
                         mime_type, file_size_bytes, storage_path, uploaded_by)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    RETURNING id
                    """,
                    (rs, rowNum) -> rs.getObject("id", UUID.class),
                    batchId, request.courseId(), request.title().trim(),
                    request.category().trim(), request.description() == null ? "" : request.description().trim(),
                    request.fileName().trim(), request.mimeType().trim().toLowerCase(Locale.ROOT),
                    request.sizeBytes(), request.storagePath().trim(), userId);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This file has already been published or its course is no longer available.");
        }

        return findMaterial(userId, materialId);
    }

    @Transactional
    public BatchMaterialResponse getMaterial(Jwt jwt, UUID materialId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        List<BatchMaterialResponse> results = jdbc.query(materialSelect() + """
                WHERE material.id = ?
                """, MATERIAL_MAPPER, userId, materialId);
        if (results.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "The shared material is not available to your account.");
        }
        return results.getFirst();
    }

    @Transactional
    public NoteResponse saveMaterialToNotes(Jwt jwt, UUID batchId, UUID materialId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireBatchAccess(batchId);

        SavedMaterial saved = jdbc.query("""
                SELECT material.title, material.category, material.description, material.file_name,
                       course.course_code, batch.name AS batch_name
                FROM public.batch_materials material
                JOIN public.batch_courses course
                  ON course.id = material.course_id AND course.batch_id = material.batch_id
                JOIN public.batch_communities batch ON batch.id = material.batch_id
                WHERE material.id = ? AND material.batch_id = ?
                """,
                rs -> rs.next()
                        ? new SavedMaterial(rs.getString("title"), rs.getString("category"),
                                rs.getString("description"), rs.getString("file_name"),
                                rs.getString("course_code"), rs.getString("batch_name"))
                        : null,
                materialId, batchId);

        if (saved == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Shared material not found.");
        }

        String body = "Shared resource saved from " + saved.batchName() + ".\n"
                + "Category: " + saved.category() + "\n"
                + "File: " + saved.fileName()
                + (saved.description().isBlank() ? "" : "\n\n" + saved.description());

        jdbc.update("""
                INSERT INTO public.personal_notes
                    (user_id, title, course_code, body, source_material_id)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (user_id, source_material_id)
                    WHERE source_material_id IS NOT NULL
                DO NOTHING
                """, userId, saved.title(), saved.courseCode(), body, materialId);

        return jdbc.queryForObject("""
                SELECT id, title, course_code, body, created_at, updated_at, source_material_id
                FROM public.personal_notes
                WHERE user_id = ? AND source_material_id = ?
                """, NOTE_MAPPER, userId, materialId);
    }

    private String materialSelect() {
        return """
                SELECT material.id, material.batch_id, material.course_id,
                       course.course_code, course.course_name,
                       material.title, material.category, material.description,
                       material.file_name, material.mime_type, material.file_size_bytes,
                       material.storage_path, batch.name AS batch_name,
                       profile.full_name AS uploaded_by_name, material.created_at,
                       EXISTS (
                           SELECT 1 FROM public.personal_notes saved
                           WHERE saved.user_id = ? AND saved.source_material_id = material.id
                       ) AS saved_to_my_notes
                FROM public.batch_materials material
                JOIN public.batch_courses course
                  ON course.id = material.course_id AND course.batch_id = material.batch_id
                JOIN public.batch_communities batch ON batch.id = material.batch_id
                LEFT JOIN app_private.batch_member_profiles profile
                       ON profile.batch_id = material.batch_id AND profile.user_id = material.uploaded_by
                """;
    }

    private BatchMaterialResponse findMaterial(UUID userId, UUID materialId) {
        List<BatchMaterialResponse> results = jdbc.query(materialSelect() + """
                WHERE material.id = ?
                """, MATERIAL_MAPPER, userId, materialId);
        if (results.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Published material not found.");
        }
        return results.getFirst();
    }

    private BatchCourseResponse getCourse(UUID batchId, UUID courseId) {
        List<BatchCourseResponse> results = jdbc.query("""
                SELECT c.id, c.batch_id, c.course_code, c.course_name, c.description,
                       profile.full_name AS created_by_name, c.created_at
                FROM public.batch_courses c
                LEFT JOIN app_private.batch_member_profiles profile
                       ON profile.batch_id = c.batch_id AND profile.user_id = c.created_by
                WHERE c.batch_id = ? AND c.id = ?
                """, COURSE_MAPPER, batchId, courseId);
        if (results.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found.");
        }
        return results.getFirst();
    }

    private void validateMaterialRequest(UUID batchId, BatchMaterialRequest request) {
        if (!ALLOWED_CATEGORIES.contains(request.category().trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select a supported material category.");
        }
        String mimeType = request.mimeType().trim().toLowerCase(Locale.ROOT);
        if (!ALLOWED_MIME_TYPES.contains(mimeType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This file type is not supported.");
        }
        if (request.sizeBytes() <= 0 || request.sizeBytes() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Files must be between 1 byte and 6 MB.");
        }

        String prefix = batchId + "/" + request.courseId() + "/";
        String path = request.storagePath().trim();
        if (!path.startsWith(prefix) || path.length() > 600 || path.contains("..")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid private storage path.");
        }
        String[] segments = path.substring(prefix.length()).split("/", -1);
        if (segments.length != 2 || segments[1].isBlank() || segments[1].contains("/")
                || !segments[1].matches("[A-Za-z0-9 _.,'!&$@=;:+?()\\-]+")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid uploaded file name.");
        }
        try {
            UUID.fromString(segments[0]);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid storage upload identifier.");
        }
    }

    private void requireBatchAccess(UUID batchId) {
        Boolean allowed = jdbc.queryForObject("""
                SELECT app_private.is_batch_member(?) OR app_private.is_batch_admin(?)
                """, Boolean.class, batchId, batchId);
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Join this batch community before accessing its course materials.");
        }
    }

    private void requireBatchManager(UUID batchId) {
        Boolean allowed = jdbc.queryForObject(
                "SELECT app_private.can_manage_batch(?)", Boolean.class, batchId);
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only an appointed CR, ACR or authorized administrator can manage course materials.");
        }
    }

    private UUID authenticatedUser(Jwt jwt) {
        try {
            return rlsContext.userIdFromSubject(jwt.getSubject());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, exception.getMessage());
        }
    }

    private record SavedMaterial(String title, String category, String description,
                                 String fileName, String courseCode, String batchName) { }
}
