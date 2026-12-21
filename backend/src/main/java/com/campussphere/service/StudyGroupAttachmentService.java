package com.campussphere.service;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import com.campussphere.config.RlsContext;
import com.campussphere.model.StudyGroupAttachmentRequest;
import com.campussphere.model.StudyGroupAttachmentResponse;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudyGroupAttachmentService {
    private static final long MAX_FILE_SIZE = 10L * 1024L * 1024L;
    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-powerpoint",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "image/png", "image/jpeg", "text/plain", "application/zip", "application/x-zip-compressed"
    );

    private final JdbcTemplate jdbc;
    private final RlsContext rlsContext;

    private static final RowMapper<StudyGroupAttachmentResponse> MAPPER = (rs, rowNum) ->
            new StudyGroupAttachmentResponse(
                    rs.getObject("id", UUID.class),
                    rs.getObject("group_id", UUID.class),
                    rs.getObject("post_id", UUID.class),
                    rs.getObject("uploader_id", UUID.class),
                    rs.getString("file_name"),
                    rs.getString("mime_type"),
                    rs.getLong("size_bytes"),
                    rs.getString("storage_path"),
                    rs.getTimestamp("created_at").toInstant()
            );

    public StudyGroupAttachmentService(JdbcTemplate jdbc, RlsContext rlsContext) {
        this.jdbc = jdbc;
        this.rlsContext = rlsContext;
    }

    @Transactional
    public List<StudyGroupAttachmentResponse> list(Jwt jwt, UUID groupId, UUID postId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireGroupMemberOrManager(groupId);
        requireVisiblePost(groupId, postId);
        return jdbc.query("""
                SELECT id, group_id, post_id, uploader_id, file_name,
                       mime_type, size_bytes, storage_path, created_at
                FROM public.study_group_attachments
                WHERE group_id = ? AND post_id = ?
                ORDER BY created_at
                """, MAPPER, groupId, postId);
    }

    @Transactional
    public StudyGroupAttachmentResponse create(Jwt jwt, UUID groupId, UUID postId,
                                                StudyGroupAttachmentRequest request) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireGroupMember(groupId);
        requireVisiblePost(groupId, postId);
        validate(userId, groupId, postId, request);

        Integer uploadedObjectCount = jdbc.queryForObject("""
                SELECT count(*) FROM storage.objects
                WHERE bucket_id = 'study-group-files'
                  AND name = ?
                  AND owner_id = ?
                  AND CASE
                        WHEN COALESCE(metadata->>'size', '') ~ '^[0-9]+        jdbc.queryForObject("""
                SELECT id FROM public.study_group_posts
                WHERE id = ? AND group_id = ? AND moderation_status = 'VISIBLE'
                FOR UPDATE
                """, UUID.class, postId, groupId);
        Integer existingCount = jdbc.queryForObject("""
                SELECT count(*) FROM public.study_group_attachments
                WHERE group_id = ? AND post_id = ?
                """, Integer.class, groupId, postId);
        if (existingCount != null && existingCount >= 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A discussion post can contain up to five attachments.");
        }

        try {
            jdbc.update("""
                    INSERT INTO public.study_group_attachments
                        (id, group_id, post_id, batch_id, uploader_id, file_name,
                         mime_type, size_bytes, storage_path)
                    SELECT ?, ?, ?, post.batch_id, ?, ?, ?, ?, ?
                    FROM public.study_group_posts post
                    WHERE post.id = ? AND post.group_id = ?
                      AND post.moderation_status = 'VISIBLE'
                    """,
                    request.id(), groupId, postId, userId, request.fileName().trim(),
                    request.mimeType().trim().toLowerCase(Locale.ROOT),
                    request.sizeBytes(), request.storagePath().trim(), postId, groupId);
            return find(groupId, postId, request.id());
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The attachment record already exists or the private object path is invalid.");
        }
    }

    @Transactional
    public void delete(Jwt jwt, UUID groupId, UUID attachmentId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        List<StudyGroupAttachmentResponse> rows = jdbc.query("""
                SELECT id, group_id, post_id, uploader_id, file_name,
                       mime_type, size_bytes, storage_path, created_at
                FROM public.study_group_attachments
                WHERE group_id = ? AND id = ?
                """, MAPPER, groupId, attachmentId);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Attachment not found.");
        }
        StudyGroupAttachmentResponse attachment = rows.getFirst();
        if (!attachment.uploaderId().equals(userId)) requireGroupManager(groupId);
        jdbc.update("DELETE FROM public.study_group_attachments WHERE group_id = ? AND id = ?",
                groupId, attachmentId);
    }

    private StudyGroupAttachmentResponse find(UUID groupId, UUID postId, UUID id) {
        List<StudyGroupAttachmentResponse> rows = jdbc.query("""
                SELECT id, group_id, post_id, uploader_id, file_name,
                       mime_type, size_bytes, storage_path, created_at
                FROM public.study_group_attachments
                WHERE group_id = ? AND post_id = ? AND id = ?
                """, MAPPER, groupId, postId, id);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Attachment could not be found.");
        }
        return rows.getFirst();
    }

    private void validate(UUID userId, UUID groupId, UUID postId,
                          StudyGroupAttachmentRequest request) {
        String mimeType = request.mimeType().trim().toLowerCase(Locale.ROOT);
        if (!ALLOWED_MIME_TYPES.contains(mimeType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This attachment type is not supported.");
        }
        if (request.sizeBytes() == null || request.sizeBytes() <= 0 || request.sizeBytes() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Attachments must be between 1 byte and 10 MB.");
        }
        String fileName = request.fileName().trim();
        if (fileName.isBlank() || fileName.length() > 255 || fileName.contains("/")
                || fileName.contains("\\") || fileName.contains("..")
                || !fileName.matches("[A-Za-z0-9 _.,'!&$@=;:+?()\\-]+")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The attachment filename contains unsupported characters.");
        }
        String expectedPath = groupId + "/" + postId + "/" + userId + "/"
                + request.id() + "/" + fileName;
        if (!expectedPath.equals(request.storagePath().trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The attachment path must match this group, post and account.");
        }
    }

    private void requireVisiblePost(UUID groupId, UUID postId) {
        Integer count = jdbc.queryForObject("""
                SELECT count(*) FROM public.study_group_posts
                WHERE id = ? AND group_id = ? AND moderation_status = 'VISIBLE'
                """, Integer.class, postId, groupId);
        if (count == null || count == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Discussion post not found.");
        }
    }

    private void requireGroupMember(UUID groupId) {
        Boolean allowed = jdbc.queryForObject(
                "SELECT app_private.is_study_group_member(?)", Boolean.class, groupId);
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Join this study group to access attachments.");
        }
    }

    private void requireGroupMemberOrManager(UUID groupId) {
        Boolean allowed = jdbc.queryForObject(
                "SELECT app_private.is_study_group_member(?) OR app_private.can_manage_study_group(?)",
                Boolean.class, groupId, groupId);
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Join this study group or hold a batch moderation role to view attachments.");
        }
    }

    private void requireGroupManager(UUID groupId) {
        Boolean allowed = jdbc.queryForObject(
                "SELECT app_private.can_manage_study_group(?)", Boolean.class, groupId);
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the uploader or a group moderator can remove this attachment.");
        }
    }

    private UUID authenticatedUser(Jwt jwt) {
        try { return rlsContext.userIdFromSubject(jwt.getSubject()); }
        catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, exception.getMessage());
        }
    }
}

                        THEN (metadata->>'size')::bigint = ?
                        ELSE false
                      END
                """, Integer.class, request.storagePath().trim(),
                userId.toString(), request.sizeBytes());
        if (uploadedObjectCount == null || uploadedObjectCount != 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Upload the attachment to private group storage before registering it.");
        }

        // Serialize attachment registrations for this post so the per-post cap cannot be raced.
        jdbc.queryForObject("""
                SELECT id FROM public.study_group_posts
                WHERE id = ? AND group_id = ? AND moderation_status = 'VISIBLE'
                FOR UPDATE
                """, UUID.class, postId, groupId);
        Integer existingCount = jdbc.queryForObject("""
                SELECT count(*) FROM public.study_group_attachments
                WHERE group_id = ? AND post_id = ?
                """, Integer.class, groupId, postId);
        if (existingCount != null && existingCount >= 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A discussion post can contain up to five attachments.");
        }

        try {
            jdbc.update("""
                    INSERT INTO public.study_group_attachments
                        (id, group_id, post_id, batch_id, uploader_id, file_name,
                         mime_type, size_bytes, storage_path)
                    SELECT ?, ?, ?, post.batch_id, ?, ?, ?, ?, ?
                    FROM public.study_group_posts post
                    WHERE post.id = ? AND post.group_id = ?
                      AND post.moderation_status = 'VISIBLE'
                    """,
                    request.id(), groupId, postId, userId, request.fileName().trim(),
                    request.mimeType().trim().toLowerCase(Locale.ROOT),
                    request.sizeBytes(), request.storagePath().trim(), postId, groupId);
            return find(groupId, postId, request.id());
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The attachment record already exists or the private object path is invalid.");
        }
    }

    @Transactional
    public void delete(Jwt jwt, UUID groupId, UUID attachmentId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        List<StudyGroupAttachmentResponse> rows = jdbc.query("""
                SELECT id, group_id, post_id, uploader_id, file_name,
                       mime_type, size_bytes, storage_path, created_at
                FROM public.study_group_attachments
                WHERE group_id = ? AND id = ?
                """, MAPPER, groupId, attachmentId);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Attachment not found.");
        }
        StudyGroupAttachmentResponse attachment = rows.getFirst();
        if (!attachment.uploaderId().equals(userId)) requireGroupManager(groupId);
        jdbc.update("DELETE FROM public.study_group_attachments WHERE group_id = ? AND id = ?",
                groupId, attachmentId);
    }

    private StudyGroupAttachmentResponse find(UUID groupId, UUID postId, UUID id) {
        List<StudyGroupAttachmentResponse> rows = jdbc.query("""
                SELECT id, group_id, post_id, uploader_id, file_name,
                       mime_type, size_bytes, storage_path, created_at
                FROM public.study_group_attachments
                WHERE group_id = ? AND post_id = ? AND id = ?
                """, MAPPER, groupId, postId, id);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Attachment could not be found.");
        }
        return rows.getFirst();
    }

    private void validate(UUID userId, UUID groupId, UUID postId,
                          StudyGroupAttachmentRequest request) {
        String mimeType = request.mimeType().trim().toLowerCase(Locale.ROOT);
        if (!ALLOWED_MIME_TYPES.contains(mimeType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This attachment type is not supported.");
        }
        if (request.sizeBytes() == null || request.sizeBytes() <= 0 || request.sizeBytes() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Attachments must be between 1 byte and 10 MB.");
        }
        String fileName = request.fileName().trim();
        if (fileName.isBlank() || fileName.length() > 255 || fileName.contains("/")
                || fileName.contains("\\") || fileName.contains("..")
                || !fileName.matches("[A-Za-z0-9 _.,'!&$@=;:+?()\\-]+")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The attachment filename contains unsupported characters.");
        }
        String expectedPath = groupId + "/" + postId + "/" + userId + "/"
                + request.id() + "/" + fileName;
        if (!expectedPath.equals(request.storagePath().trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The attachment path must match this group, post and account.");
        }
    }

    private void requireVisiblePost(UUID groupId, UUID postId) {
        Integer count = jdbc.queryForObject("""
                SELECT count(*) FROM public.study_group_posts
                WHERE id = ? AND group_id = ? AND moderation_status = 'VISIBLE'
                """, Integer.class, postId, groupId);
        if (count == null || count == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Discussion post not found.");
        }
    }

    private void requireGroupMember(UUID groupId) {
        Boolean allowed = jdbc.queryForObject(
                "SELECT app_private.is_study_group_member(?)", Boolean.class, groupId);
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Join this study group to access attachments.");
        }
    }

    private void requireGroupMemberOrManager(UUID groupId) {
        Boolean allowed = jdbc.queryForObject(
                "SELECT app_private.is_study_group_member(?) OR app_private.can_manage_study_group(?)",
                Boolean.class, groupId, groupId);
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Join this study group or hold a batch moderation role to view attachments.");
        }
    }

    private void requireGroupManager(UUID groupId) {
        Boolean allowed = jdbc.queryForObject(
                "SELECT app_private.can_manage_study_group(?)", Boolean.class, groupId);
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the uploader or a group moderator can remove this attachment.");
        }
    }

    private UUID authenticatedUser(Jwt jwt) {
        try { return rlsContext.userIdFromSubject(jwt.getSubject()); }
        catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, exception.getMessage());
        }
    }
}
