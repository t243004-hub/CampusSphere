package com.campussphere.service;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import com.campussphere.config.RlsContext;
import com.campussphere.model.StudyGroupReportDecisionRequest;
import com.campussphere.model.StudyGroupReportRequest;
import com.campussphere.model.StudyGroupReportResponse;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudyGroupModerationService {
    private static final Set<String> REASONS = Set.of(
            "SPAM", "HARASSMENT", "INAPPROPRIATE", "MISINFORMATION", "OTHER"
    );

    private final JdbcTemplate jdbc;
    private final RlsContext rlsContext;

    private static final RowMapper<StudyGroupReportResponse> MAPPER = (rs, rowNum) ->
            new StudyGroupReportResponse(
                    rs.getObject("id", UUID.class),
                    rs.getObject("group_id", UUID.class),
                    rs.getObject("post_id", UUID.class),
                    rs.getObject("comment_id", UUID.class),
                    rs.getObject("reporter_id", UUID.class),
                    rs.getString("reporter_name"),
                    rs.getString("reason"),
                    rs.getString("details"),
                    rs.getString("status"),
                    rs.getString("resolution_note"),
                    rs.getString("content_excerpt"),
                    rs.getTimestamp("created_at").toInstant(),
                    rs.getTimestamp("reviewed_at") == null ? null : rs.getTimestamp("reviewed_at").toInstant(),
                    rs.getString("reviewer_name")
            );

    public StudyGroupModerationService(JdbcTemplate jdbc, RlsContext rlsContext) {
        this.jdbc = jdbc;
        this.rlsContext = rlsContext;
    }

    @Transactional
    public void report(Jwt jwt, UUID groupId, UUID postId, StudyGroupReportRequest request) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireGroupMember(groupId);
        requireVisiblePost(groupId, postId);

        String reason = request.reason().trim().toUpperCase(Locale.ROOT);
        if (!REASONS.contains(reason)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a supported report reason.");
        }
        String details = request.details() == null ? "" : request.details().trim();
        if (request.commentId() != null) requireVisibleComment(groupId, postId, request.commentId());

        try {
            jdbc.update("""
                    INSERT INTO public.study_group_reports
                        (group_id, post_id, comment_id, batch_id, reporter_id, reason, details)
                    SELECT ?, ?, ?, post.batch_id, ?, ?, ?
                    FROM public.study_group_posts post
                    WHERE post.id = ? AND post.group_id = ?
                    """,
                    groupId, postId, request.commentId(), userId, reason, details, postId, groupId);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "You have already submitted an open report for this content.");
        }
    }

    @Transactional
    public List<StudyGroupReportResponse> list(Jwt jwt, UUID groupId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireGroupManager(groupId);
        return jdbc.query("""
                SELECT report.id, report.group_id, report.post_id, report.comment_id,
                       report.reporter_id, reporter.full_name AS reporter_name,
                       report.reason, report.details, report.status, report.resolution_note,
                       CASE WHEN report.comment_id IS NULL THEN post.content ELSE comment.body END AS content_excerpt,
                       report.created_at, report.reviewed_at, reviewer.full_name AS reviewer_name
                FROM public.study_group_reports report
                LEFT JOIN app_private.batch_member_profiles reporter
                  ON reporter.batch_id = report.batch_id AND reporter.user_id = report.reporter_id
                LEFT JOIN app_private.batch_member_profiles reviewer
                  ON reviewer.batch_id = report.batch_id AND reviewer.user_id = report.reviewed_by
                JOIN public.study_group_posts post
                  ON post.id = report.post_id AND post.group_id = report.group_id
                LEFT JOIN public.study_group_comments comment
                  ON comment.id = report.comment_id AND comment.post_id = report.post_id
                 AND comment.group_id = report.group_id
                WHERE report.group_id = ?
                ORDER BY CASE report.status WHEN 'OPEN' THEN 0 ELSE 1 END, report.created_at DESC
                LIMIT 100
                """, MAPPER, groupId);
    }

    @Transactional
    public void decide(Jwt jwt, UUID groupId, UUID reportId,
                       StudyGroupReportDecisionRequest request) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireGroupManager(groupId);

        String status = request.status().trim().toUpperCase(Locale.ROOT);
        if (!Set.of("RESOLVED", "DISMISSED").contains(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A report can only be resolved or dismissed.");
        }
        if (request.removeContent() && !"RESOLVED".equals(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Content can only be removed when a report is resolved.");
        }

        List<ReportTarget> rows = jdbc.query("""
                SELECT post.id AS post_id, report.comment_id
                FROM public.study_group_reports report
                JOIN public.study_group_posts post ON post.id = report.post_id
                WHERE report.group_id = ? AND report.id = ?
                """, (rs, rowNum) -> new ReportTarget(
                rs.getObject("post_id", UUID.class),
                rs.getObject("comment_id", UUID.class)), groupId, reportId);
        if (rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found.");
        ReportTarget target = rows.getFirst();

        if (request.removeContent()) {
            String note = request.resolutionNote() == null ? "Removed after moderator review."
                    : request.resolutionNote().trim();
            if (target.commentId() == null) {
                jdbc.update("""
                        UPDATE public.study_group_posts
                        SET moderation_status = 'REMOVED', moderated_by = ?, moderated_at = now(),
                            moderation_note = ?, updated_at = now()
                        WHERE id = ? AND group_id = ?
                        """, userId, note, target.postId(), groupId);
            } else {
                jdbc.update("""
                        UPDATE public.study_group_comments
                        SET moderation_status = 'REMOVED', moderated_by = ?, moderated_at = now(),
                            moderation_note = ?
                        WHERE id = ? AND post_id = ? AND group_id = ?
                        """, userId, note, target.commentId(), target.postId(), groupId);
            }
        }

        int updated = jdbc.update("""
                UPDATE public.study_group_reports
                SET status = ?, resolution_note = ?, reviewed_by = ?, reviewed_at = now()
                WHERE group_id = ? AND id = ? AND status = 'OPEN'
                """, status,
                request.resolutionNote() == null ? "" : request.resolutionNote().trim(),
                userId, groupId, reportId);
        if (updated == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This report has already been reviewed.");
        }
    }

    @Transactional
    public void removeOwnOrModeratePost(Jwt jwt, UUID groupId, UUID postId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireGroupMember(groupId);
        Integer changed = jdbc.update("""
                UPDATE public.study_group_posts
                SET moderation_status = 'REMOVED', moderated_by = ?, moderated_at = now(),
                    moderation_note = 'Removed by author or group moderator', updated_at = now()
                WHERE id = ? AND group_id = ?
                  AND (author_id = ? OR app_private.can_manage_study_group(group_id))
                  AND moderation_status = 'VISIBLE'
                """, userId, postId, groupId, userId);
        if (changed == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Post not found or you do not have permission to remove it.");
        }
    }

    @Transactional
    public void removeOwnOrModerateComment(Jwt jwt, UUID groupId, UUID postId, UUID commentId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireGroupMember(groupId);
        Integer changed = jdbc.update("""
                UPDATE public.study_group_comments
                SET moderation_status = 'REMOVED', moderated_by = ?, moderated_at = now(),
                    moderation_note = 'Removed by author or group moderator'
                WHERE id = ? AND group_id = ? AND post_id = ?
                  AND (author_id = ? OR app_private.can_manage_study_group(group_id))
                  AND moderation_status = 'VISIBLE'
                """, userId, commentId, groupId, postId, userId);
        if (changed == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Reply not found or you do not have permission to remove it.");
        }
    }

    private void requireVisiblePost(UUID groupId, UUID postId) {
        Integer count = jdbc.queryForObject("""
                SELECT count(*) FROM public.study_group_posts
                WHERE id = ? AND group_id = ? AND moderation_status = 'VISIBLE'
                """, Integer.class, postId, groupId);
        if (count == null || count == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found.");
    }

    private void requireVisibleComment(UUID groupId, UUID postId, UUID commentId) {
        Integer count = jdbc.queryForObject("""
                SELECT count(*) FROM public.study_group_comments
                WHERE id = ? AND group_id = ? AND post_id = ? AND moderation_status = 'VISIBLE'
                """, Integer.class, commentId, groupId, postId);
        if (count == null || count == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reply not found.");
        }
    }

    private void requireGroupMember(UUID groupId) {
        Boolean allowed = jdbc.queryForObject(
                "SELECT app_private.is_study_group_member(?)", Boolean.class, groupId);
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Join this study group before reporting content.");
        }
    }

    private void requireGroupManager(UUID groupId) {
        Boolean allowed = jdbc.queryForObject(
                "SELECT app_private.can_manage_study_group(?)", Boolean.class, groupId);
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the group owner or batch administrator can review reports.");
        }
    }

    private UUID authenticatedUser(Jwt jwt) {
        try { return rlsContext.userIdFromSubject(jwt.getSubject()); }
        catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, exception.getMessage());
        }
    }

    private record ReportTarget(UUID postId, UUID commentId) { }
}
