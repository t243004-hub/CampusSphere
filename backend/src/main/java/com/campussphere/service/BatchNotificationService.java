package com.campussphere.service;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

import com.campussphere.config.RlsContext;
import com.campussphere.model.BatchNotificationResponse;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BatchNotificationService {
    private final JdbcTemplate jdbc;
    private final RlsContext rlsContext;

    public BatchNotificationService(JdbcTemplate jdbc, RlsContext rlsContext) {
        this.jdbc = jdbc;
        this.rlsContext = rlsContext;
    }

    private static final RowMapper<BatchNotificationResponse> MAPPER = (rs, rowNum) -> {
        Timestamp readAt = rs.getTimestamp("read_at");
        return new BatchNotificationResponse(
                rs.getObject("id", UUID.class),
                rs.getObject("batch_id", UUID.class),
                rs.getObject("announcement_id", UUID.class),
                rs.getString("title"),
                rs.getString("body"),
                rs.getString("batch_name"),
                rs.getTimestamp("created_at").toInstant(),
                readAt == null ? null : readAt.toInstant()
        );
    };

    @Transactional
    public List<BatchNotificationResponse> list(Jwt jwt) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        return jdbc.query("""
                SELECT notification.id, notification.batch_id, notification.announcement_id,
                       notification.title, notification.body, batch.name AS batch_name,
                       notification.created_at, notification.read_at
                FROM public.batch_notifications notification
                JOIN public.batch_communities batch ON batch.id = notification.batch_id
                WHERE notification.user_id = ?
                ORDER BY notification.created_at DESC
                LIMIT 100
                """, MAPPER, userId);
    }

    @Transactional
    public BatchNotificationResponse markRead(Jwt jwt, UUID notificationId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        int updated = jdbc.update("""
                UPDATE public.batch_notifications
                SET read_at = COALESCE(read_at, now())
                WHERE id = ? AND user_id = ?
                """, notificationId, userId);
        if (updated == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found.");
        }
        return findById(userId, notificationId);
    }

    @Transactional
    public int markAllRead(Jwt jwt) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        return jdbc.update("""
                UPDATE public.batch_notifications
                SET read_at = now()
                WHERE user_id = ? AND read_at IS NULL
                """, userId);
    }

    private BatchNotificationResponse findById(UUID userId, UUID notificationId) {
        List<BatchNotificationResponse> rows = jdbc.query("""
                SELECT notification.id, notification.batch_id, notification.announcement_id,
                       notification.title, notification.body, batch.name AS batch_name,
                       notification.created_at, notification.read_at
                FROM public.batch_notifications notification
                JOIN public.batch_communities batch ON batch.id = notification.batch_id
                WHERE notification.user_id = ? AND notification.id = ?
                """, MAPPER, userId, notificationId);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found.");
        }
        return rows.getFirst();
    }

    private UUID authenticatedUser(Jwt jwt) {
        try {
            return rlsContext.userIdFromSubject(jwt.getSubject());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, exception.getMessage());
        }
    }
}
