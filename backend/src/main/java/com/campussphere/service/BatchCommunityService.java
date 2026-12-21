package com.campussphere.service;

import java.security.SecureRandom;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.campussphere.config.RlsContext;
import com.campussphere.model.BatchAnnouncementRequest;
import com.campussphere.model.BatchAnnouncementResponse;
import com.campussphere.model.BatchCommunityRequest;
import com.campussphere.model.BatchCommunityResponse;
import com.campussphere.model.BatchMemberResponse;
import com.campussphere.model.JoinBatchRequest;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BatchCommunityService {
    private static final String INVITE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final JdbcTemplate jdbc;
    private final RlsContext rlsContext;

    public BatchCommunityService(JdbcTemplate jdbc, RlsContext rlsContext) {
        this.jdbc = jdbc;
        this.rlsContext = rlsContext;
    }

    private static final RowMapper<BatchCommunityResponse> COMMUNITY_MAPPER = (rs, rowNum) ->
            new BatchCommunityResponse(
                    rs.getObject("id", UUID.class),
                    rs.getString("name"),
                    rs.getString("department"),
                    rs.getString("semester"),
                    rs.getString("description"),
                    rs.getString("invite_code"),
                    rs.getString("membership_role"),
                    rs.getInt("member_count"),
                    rs.getTimestamp("created_at").toInstant(),
                    rs.getObject("academic_department_id", UUID.class),
                    rs.getObject("academic_program_id", UUID.class),
                    rs.getObject("academic_term_id", UUID.class),
                    rs.getBoolean("is_official")
            );

    private static final RowMapper<BatchMemberResponse> MEMBER_MAPPER = (rs, rowNum) ->
            new BatchMemberResponse(
                    rs.getObject("user_id", UUID.class),
                    rs.getString("full_name"),
                    rs.getString("student_id"),
                    rs.getString("department"),
                    rs.getString("semester"),
                    rs.getString("membership_role"),
                    rs.getTimestamp("joined_at").toInstant()
            );

    private static final RowMapper<BatchAnnouncementResponse> ANNOUNCEMENT_MAPPER = (rs, rowNum) ->
            new BatchAnnouncementResponse(
                    rs.getObject("id", UUID.class),
                    rs.getObject("batch_id", UUID.class),
                    rs.getString("title"),
                    rs.getString("announcement_type"),
                    rs.getString("topic"),
                    rs.getObject("event_date", java.time.LocalDate.class),
                    rs.getObject("start_time", java.time.LocalTime.class),
                    rs.getObject("end_time", java.time.LocalTime.class),
                    rs.getString("syllabus"),
                    rs.getString("details"),
                    rs.getString("status"),
                    rs.getString("created_by_name"),
                    rs.getTimestamp("created_at").toInstant()
            );

    @Transactional
    public List<BatchCommunityResponse> list(Jwt jwt) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        String sql = """
                SELECT bc.id, bc.name, bc.department, bc.semester, bc.description,
                       bc.invite_code,
                       COALESCE(mine.membership_role,
                           CASE WHEN app_private.is_batch_admin(bc.id) THEN 'ADMIN' ELSE 'STUDENT' END
                       ) AS membership_role,
                       COUNT(members.id)::int AS member_count,
                       bc.created_at,
                       bc.academic_department_id, bc.academic_program_id,
                       bc.academic_term_id, bc.is_official
                FROM public.batch_communities bc
                LEFT JOIN public.batch_memberships mine
                       ON mine.batch_id = bc.id AND mine.user_id = ? AND mine.status = 'ACTIVE'
                LEFT JOIN public.batch_memberships members
                       ON members.batch_id = bc.id AND members.status = 'ACTIVE'
                WHERE bc.is_active = true
                  AND (mine.user_id IS NOT NULL OR app_private.is_batch_admin(bc.id))
                GROUP BY bc.id, mine.membership_role
                ORDER BY bc.name
                """;
        return jdbc.query(sql, COMMUNITY_MAPPER, userId);
    }

    @Transactional
    public BatchCommunityResponse create(Jwt jwt, BatchCommunityRequest request) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);

        String inviteCode = newInviteCode();
        UUID batchId;
        try {
            batchId = jdbc.queryForObject("""
                    INSERT INTO public.batch_communities
                        (name, department, semester, description, invite_code, created_by)
                    VALUES (?, ?, ?, ?, ?, ?)
                    RETURNING id
                    """,
                    (rs, rowNum) -> rs.getObject("id", UUID.class),
                    request.name().trim(),
                    request.department().trim(),
                    request.semester().trim(),
                    request.description() == null ? "" : request.description().trim(),
                    inviteCode,
                    userId
            );
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Could not create this community. Please try again.");
        }

        jdbc.update("""
                INSERT INTO public.batch_memberships
                    (batch_id, user_id, membership_role, status)
                VALUES (?, ?, 'STUDENT', 'ACTIVE')
                """, batchId, userId);

        return getForMember(userId, batchId);
    }

    @Transactional
    public BatchCommunityResponse join(Jwt jwt, JoinBatchRequest request) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        String inviteCode = request.inviteCode().trim().toUpperCase(Locale.ROOT);
        rlsContext.setBatchJoinCode(inviteCode);

        UUID batchId = jdbc.query("""
                SELECT id FROM public.batch_communities
                WHERE invite_code = ? AND is_active = true
                """,
                rs -> rs.next() ? rs.getObject("id", UUID.class) : null,
                inviteCode
        );
        if (batchId == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No active community uses that invite code.");
        }

        String existingStatus = jdbc.query("""
                SELECT status FROM public.batch_memberships
                WHERE batch_id = ? AND user_id = ?
                """,
                rs -> rs.next() ? rs.getString("status") : null,
                batchId, userId
        );

        if ("ACTIVE".equals(existingStatus)) {
            return getForMember(userId, batchId);
        }
        if ("LEFT".equals(existingStatus)) {
            // A member can remove their own inactive membership and rejoin through a valid invite code.
            jdbc.update("""
                    DELETE FROM public.batch_memberships
                    WHERE batch_id = ? AND user_id = ? AND status = 'LEFT'
                    """, batchId, userId);
        }

        jdbc.update("""
                INSERT INTO public.batch_memberships
                    (batch_id, user_id, membership_role, status)
                VALUES (?, ?, 'STUDENT', 'ACTIVE')
                """, batchId, userId);

        return getForMember(userId, batchId);
    }

    @Transactional
    public List<BatchMemberResponse> members(Jwt jwt, UUID batchId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        // The private view only returns names and student information for the caller's own batch.
        return jdbc.query("""
                SELECT user_id, full_name, student_id, department, semester,
                       membership_role, joined_at
                FROM app_private.batch_member_profiles
                WHERE batch_id = ?
                ORDER BY CASE membership_role WHEN 'CR' THEN 0 WHEN 'ACR' THEN 1 ELSE 2 END,
                         full_name
                """, MEMBER_MAPPER, batchId);
    }

    @Transactional
    public BatchMemberResponse appointRole(Jwt jwt, UUID batchId, UUID targetUserId, String requestedRole) {
        UUID actorId = authenticatedUser(jwt);
        rlsContext.apply(actorId);

        String role = requestedRole == null ? "" : requestedRole.trim().toUpperCase(Locale.ROOT);
        if (!List.of("STUDENT", "CR", "ACR").contains(role)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role must be STUDENT, CR or ACR.");
        }

        requireBatchAdmin(batchId);

        Integer targetExists = jdbc.queryForObject("""
                SELECT count(*) FROM public.batch_memberships
                WHERE batch_id = ? AND user_id = ? AND status = 'ACTIVE'
                """, Integer.class, batchId, targetUserId);
        if (targetExists == null || targetExists == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "The selected student is not an active member of this batch.");
        }

        if ("CR".equals(role)) {
            // The partial unique index permits only one active CR for each batch.
            jdbc.update("""
                    UPDATE public.batch_memberships
                    SET membership_role = 'STUDENT', appointed_by = NULL, updated_at = now()
                    WHERE batch_id = ? AND status = 'ACTIVE'
                      AND membership_role = 'CR' AND user_id <> ?
                    """, batchId, targetUserId);
        }

        int changed = jdbc.update("""
                UPDATE public.batch_memberships
                SET membership_role = ?, appointed_by = ?, updated_at = now()
                WHERE batch_id = ? AND user_id = ? AND status = 'ACTIVE'
                """, role, actorId, batchId, targetUserId);
        if (changed == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Membership not found.");
        }

        return jdbc.query("""
                SELECT user_id, full_name, student_id, department, semester,
                       membership_role, joined_at
                FROM app_private.batch_member_profiles
                WHERE batch_id = ? AND user_id = ?
                """, rs -> rs.next() ? MEMBER_MAPPER.mapRow(rs, 0) : null, batchId, targetUserId);
    }

    @Transactional
    public List<BatchAnnouncementResponse> announcements(Jwt jwt, UUID batchId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        return jdbc.query("""
                SELECT a.id, a.batch_id, a.title, a.announcement_type, a.topic,
                       a.event_date, a.start_time, a.end_time, a.syllabus, a.details,
                       a.status, member.full_name AS created_by_name, a.created_at
                FROM public.batch_announcements a
                LEFT JOIN app_private.batch_member_profiles member
                       ON member.batch_id = a.batch_id AND member.user_id = a.created_by
                WHERE a.batch_id = ?
                ORDER BY a.created_at DESC
                """, ANNOUNCEMENT_MAPPER, batchId);
    }

    @Transactional
    public BatchAnnouncementResponse createAnnouncement(Jwt jwt, UUID batchId,
                                                        BatchAnnouncementRequest request) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);

        Boolean canManage = jdbc.queryForObject(
                "SELECT app_private.can_manage_batch(?)", Boolean.class, batchId);
        if (!Boolean.TRUE.equals(canManage)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the appointed CR, ACR or an authorized administrator can publish batch announcements.");
        }
        if (request.startTime() != null && request.endTime() != null
                && request.endTime().isBefore(request.startTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "End time must be after the start time.");
        }

        UUID announcementId = jdbc.queryForObject("""
                INSERT INTO public.batch_announcements
                    (batch_id, created_by, title, announcement_type, topic,
                     event_date, start_time, end_time, syllabus, details, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'PUBLISHED')
                RETURNING id
                """,
                (rs, rowNum) -> rs.getObject("id", UUID.class),
                batchId, userId, request.title().trim(),
                request.announcementType().trim(), request.topic() == null ? "" : request.topic().trim(),
                request.eventDate(), request.startTime(), request.endTime(),
                request.syllabus() == null ? "" : request.syllabus().trim(),
                request.details() == null ? "" : request.details().trim()
        );

        return jdbc.query("""
                SELECT a.id, a.batch_id, a.title, a.announcement_type, a.topic,
                       a.event_date, a.start_time, a.end_time, a.syllabus, a.details,
                       a.status, member.full_name AS created_by_name, a.created_at
                FROM public.batch_announcements a
                LEFT JOIN app_private.batch_member_profiles member
                       ON member.batch_id = a.batch_id AND member.user_id = a.created_by
                WHERE a.id = ?
                """, rs -> rs.next() ? ANNOUNCEMENT_MAPPER.mapRow(rs, 0) : null, announcementId);
    }

    @Transactional
    public BatchAnnouncementResponse updateAnnouncement(Jwt jwt, UUID batchId, UUID announcementId,
                                                          BatchAnnouncementRequest request) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireAnnouncementManager(batchId);
        validateAnnouncementTimes(request);

        int changed = jdbc.update("""
                UPDATE public.batch_announcements
                SET title = ?, announcement_type = ?, topic = ?,
                    event_date = ?, start_time = ?, end_time = ?,
                    syllabus = ?, details = ?, updated_at = now()
                WHERE id = ? AND batch_id = ? AND status <> 'CANCELLED'
                """,
                request.title().trim(),
                request.announcementType().trim(),
                request.topic() == null ? "" : request.topic().trim(),
                request.eventDate(), request.startTime(), request.endTime(),
                request.syllabus() == null ? "" : request.syllabus().trim(),
                request.details() == null ? "" : request.details().trim(),
                announcementId, batchId
        );
        if (changed == 0) {
            Integer exists = jdbc.queryForObject("""
                    SELECT count(*) FROM public.batch_announcements
                    WHERE id = ? AND batch_id = ?
                    """, Integer.class, announcementId, batchId);
            if (exists == null || exists == 0) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Announcement not found.");
            }
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cancelled announcements cannot be edited.");
        }
        return getAnnouncement(batchId, announcementId);
    }

    @Transactional
    public BatchAnnouncementResponse cancelAnnouncement(Jwt jwt, UUID batchId, UUID announcementId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireAnnouncementManager(batchId);

        int changed = jdbc.update("""
                UPDATE public.batch_announcements
                SET status = 'CANCELLED', updated_at = now()
                WHERE id = ? AND batch_id = ? AND status <> 'CANCELLED'
                """, announcementId, batchId);
        if (changed == 0) {
            Integer exists = jdbc.queryForObject("""
                    SELECT count(*) FROM public.batch_announcements
                    WHERE id = ? AND batch_id = ?
                    """, Integer.class, announcementId, batchId);
            if (exists == null || exists == 0) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Announcement not found.");
            }
        }
        return getAnnouncement(batchId, announcementId);
    }

    private void validateAnnouncementTimes(BatchAnnouncementRequest request) {
        if (request.startTime() != null && request.endTime() != null
                && request.endTime().isBefore(request.startTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "End time must be after the start time.");
        }
    }

    private void requireAnnouncementManager(UUID batchId) {
        Boolean canManage = jdbc.queryForObject(
                "SELECT app_private.can_manage_batch(?)", Boolean.class, batchId);
        if (!Boolean.TRUE.equals(canManage)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the appointed CR, ACR or an authorized administrator can manage batch announcements.");
        }
    }

    private BatchAnnouncementResponse getAnnouncement(UUID batchId, UUID announcementId) {
        return jdbc.query("""
                SELECT a.id, a.batch_id, a.title, a.announcement_type, a.topic,
                       a.event_date, a.start_time, a.end_time, a.syllabus, a.details,
                       a.status, member.full_name AS created_by_name, a.created_at
                FROM public.batch_announcements a
                LEFT JOIN app_private.batch_member_profiles member
                       ON member.batch_id = a.batch_id AND member.user_id = a.created_by
                WHERE a.id = ? AND a.batch_id = ?
                """, rs -> rs.next() ? ANNOUNCEMENT_MAPPER.mapRow(rs, 0) : null,
                announcementId, batchId);
    }

    private BatchCommunityResponse getForMember(UUID userId, UUID batchId) {
        return jdbc.query("""
                SELECT bc.id, bc.name, bc.department, bc.semester, bc.description,
                       bc.invite_code, mine.membership_role,
                       (SELECT count(*)::int FROM public.batch_memberships members
                        WHERE members.batch_id = bc.id AND members.status = 'ACTIVE') AS member_count,
                       bc.created_at,
                       bc.academic_department_id, bc.academic_program_id,
                       bc.academic_term_id, bc.is_official
                FROM public.batch_communities bc
                JOIN public.batch_memberships mine
                  ON mine.batch_id = bc.id AND mine.user_id = ? AND mine.status = 'ACTIVE'
                WHERE bc.id = ? AND bc.is_active = true
                """, rs -> rs.next() ? COMMUNITY_MAPPER.mapRow(rs, 0) : null, userId, batchId);
    }

    private void requireBatchAdmin(UUID batchId) {
        Boolean allowed = jdbc.queryForObject(
                "SELECT app_private.is_batch_admin(?)",
                Boolean.class,
                batchId
        );
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only an authorized platform or department administrator can appoint CR/ACR roles.");
        }
    }

    private UUID authenticatedUser(Jwt jwt) {
        try {
            return rlsContext.userIdFromSubject(jwt.getSubject());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, exception.getMessage());
        }
    }

    private String newInviteCode() {
        StringBuilder code = new StringBuilder(10);
        for (int i = 0; i < 10; i++) {
            code.append(INVITE_ALPHABET.charAt(RANDOM.nextInt(INVITE_ALPHABET.length())));
        }
        return code.toString();
    }
}
