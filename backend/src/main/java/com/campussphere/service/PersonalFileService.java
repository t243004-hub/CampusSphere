package com.campussphere.service;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import com.campussphere.config.RlsContext;
import com.campussphere.model.PersonalFileRequest;
import com.campussphere.model.PersonalFileResponse;
import com.campussphere.model.PersonalFileUsageResponse;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PersonalFileService {
    private static final long MAX_FILE_SIZE = 25L * 1024L * 1024L;
    private static final long MAX_USER_STORAGE_SIZE = 250L * 1024L * 1024L;

    private static final Set<String> ALLOWED_CATEGORIES = Set.of(
            "Personal Document", "Lecture Notes", "Assignment", "Lab Report",
            "Project Resource", "Reference", "Other"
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

    private static final RowMapper<PersonalFileResponse> FILE_MAPPER = (rs, rowNum) ->
            new PersonalFileResponse(
                    rs.getObject("id", UUID.class),
                    rs.getString("file_name"),
                    rs.getString("mime_type"),
                    rs.getLong("size_bytes"),
                    rs.getString("category"),
                    rs.getString("description"),
                    rs.getString("storage_path"),
                    rs.getTimestamp("created_at").toInstant()
            );

    public PersonalFileService(JdbcTemplate jdbc, RlsContext rlsContext) {
        this.jdbc = jdbc;
        this.rlsContext = rlsContext;
    }

    @Transactional
    public List<PersonalFileResponse> list(Jwt jwt) {
        UUID ownerId = authenticatedUser(jwt);
        rlsContext.apply(ownerId);
        return jdbc.query("""
                SELECT id, file_name, mime_type, size_bytes, category,
                       description, storage_path, created_at
                FROM public.personal_files
                WHERE owner_id = ?
                ORDER BY created_at DESC
                """, FILE_MAPPER, ownerId);
    }

    @Transactional
    public PersonalFileUsageResponse usage(Jwt jwt) {
        UUID ownerId = authenticatedUser(jwt);
        rlsContext.apply(ownerId);
        return jdbc.queryForObject("""
                SELECT count(*)::bigint AS file_count,
                       COALESCE(sum(size_bytes), 0)::bigint AS used_bytes
                FROM public.personal_files
                WHERE owner_id = ?
                """, (rs, rowNum) -> {
                    long fileCount = rs.getLong("file_count");
                    long usedBytes = rs.getLong("used_bytes");
                    long availableBytes = Math.max(0L, MAX_USER_STORAGE_SIZE - usedBytes);
                    double usagePercent = Math.min(100.0,
                            Math.round(usedBytes * 1000.0 / MAX_USER_STORAGE_SIZE) / 10.0);
                    return new PersonalFileUsageResponse(fileCount, usedBytes,
                            MAX_USER_STORAGE_SIZE, availableBytes, usagePercent);
                }, ownerId);
    }

    @Transactional
    public PersonalFileResponse create(Jwt jwt, PersonalFileRequest request) {
        UUID ownerId = authenticatedUser(jwt);
        rlsContext.apply(ownerId);
        validateRequest(ownerId, request);

        try {
            UUID id = jdbc.queryForObject("""
                    INSERT INTO public.personal_files
                        (id, owner_id, file_name, mime_type, size_bytes,
                         category, description, storage_path)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    RETURNING id
                    """, UUID.class,
                    request.id(), ownerId, request.fileName().trim(),
                    request.mimeType().trim().toLowerCase(Locale.ROOT),
                    request.sizeBytes(), request.category().trim(),
                    request.description() == null ? "" : request.description().trim(),
                    request.storagePath().trim());
            return find(ownerId, id);
        } catch (DataIntegrityViolationException exception) {
            String causeMessage = exception.getMostSpecificCause() == null
                    ? "" : String.valueOf(exception.getMostSpecificCause().getMessage());
            if (causeMessage.toLowerCase(Locale.ROOT).contains("personal storage quota exceeded")) {
                throw new ResponseStatusException(HttpStatus.INSUFFICIENT_STORAGE,
                        "Your personal storage limit is 250 MiB. Delete older files or choose a smaller file.");
            }
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This file record already exists or the private storage object does not match the metadata.");
        }
    }

    @Transactional
    public void delete(Jwt jwt, UUID fileId) {
        UUID ownerId = authenticatedUser(jwt);
        rlsContext.apply(ownerId);
        int deleted = jdbc.update("""
                DELETE FROM public.personal_files
                WHERE id = ? AND owner_id = ?
                """, fileId, ownerId);
        if (deleted == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "The file does not exist or does not belong to your account.");
        }
    }

    private PersonalFileResponse find(UUID ownerId, UUID fileId) {
        List<PersonalFileResponse> files = jdbc.query("""
                SELECT id, file_name, mime_type, size_bytes, category,
                       description, storage_path, created_at
                FROM public.personal_files
                WHERE owner_id = ? AND id = ?
                """, FILE_MAPPER, ownerId, fileId);
        if (files.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "The uploaded file record could not be found.");
        }
        return files.getFirst();
    }

    private void validateRequest(UUID ownerId, PersonalFileRequest request) {
        String mimeType = request.mimeType().trim().toLowerCase(Locale.ROOT);
        if (!ALLOWED_MIME_TYPES.contains(mimeType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "This file type is not supported.");
        }
        if (request.sizeBytes() == null || request.sizeBytes() <= 0
                || request.sizeBytes() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Files must be between 1 byte and 25 MB.");
        }
        if (!ALLOWED_CATEGORIES.contains(request.category().trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Select a supported file category.");
        }

        String fileName = request.fileName().trim();
        if (fileName.isBlank() || fileName.length() > 255
                || fileName.contains("/") || fileName.contains("\\")
                || fileName.contains("..")
                || !fileName.matches("[A-Za-z0-9 _.,'!&$@=;:+?()\\-]+")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The file name contains unsupported characters.");
        }

        String expectedPath = ownerId + "/" + request.id() + "/" + fileName;
        if (!expectedPath.equals(request.storagePath().trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The private storage path must belong to your account and match the file record.");
        }
    }

    private UUID authenticatedUser(Jwt jwt) {
        try {
            return rlsContext.userIdFromSubject(jwt.getSubject());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, exception.getMessage());
        }
    }
}
