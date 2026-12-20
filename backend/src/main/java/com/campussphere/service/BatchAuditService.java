package com.campussphere.service;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

import com.campussphere.config.RlsContext;
import com.campussphere.model.BatchAuditResponse;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BatchAuditService {
    private final JdbcTemplate jdbc;
    private final RlsContext rlsContext;

    public BatchAuditService(JdbcTemplate jdbc, RlsContext rlsContext) {
        this.jdbc = jdbc;
        this.rlsContext = rlsContext;
    }

    private static final RowMapper<BatchAuditResponse> MAPPER = (rs, rowNum) -> {
        Timestamp created = rs.getTimestamp("created_at");
        return new BatchAuditResponse(
                rs.getObject("id", UUID.class),
                rs.getObject("batch_id", UUID.class),
                rs.getObject("actor_id", UUID.class),
                rs.getString("actor_name"),
                rs.getString("action"),
                rs.getString("entity_type"),
                rs.getObject("entity_id", UUID.class),
                rs.getString("summary"),
                rs.getString("metadata"),
                created.toInstant()
        );
    };

    @Transactional
    public List<BatchAuditResponse> list(Jwt jwt, UUID batchId, int requestedLimit) {
        UUID userId;
        try {
            userId = rlsContext.userIdFromSubject(jwt.getSubject());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, exception.getMessage());
        }
        rlsContext.apply(userId);
        Boolean allowed = jdbc.queryForObject(
                "SELECT app_private.is_batch_admin(?)",
                Boolean.class,
                batchId
        );
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only an authorised department or platform administrator can view this audit log.");
        }

        int limit = Math.max(1, Math.min(requestedLimit, 100));
        return jdbc.query("""
                SELECT entry.id, entry.batch_id, entry.actor_id,
                       COALESCE(profile.full_name,
                           CASE WHEN entry.actor_id IS NULL THEN 'System' ELSE 'Former member' END) AS actor_name,
                       entry.action, entry.entity_type, entry.entity_id,
                       entry.summary, entry.metadata::text AS metadata, entry.created_at
                FROM public.batch_audit_log entry
                LEFT JOIN app_private.batch_member_profiles profile
                  ON profile.batch_id = entry.batch_id
                 AND profile.user_id = entry.actor_id
                WHERE entry.batch_id = ?
                ORDER BY entry.created_at DESC
                LIMIT ?
                """, MAPPER, batchId, limit);
    }
}
