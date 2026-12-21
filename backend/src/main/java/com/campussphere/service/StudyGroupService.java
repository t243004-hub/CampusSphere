package com.campussphere.service;

import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import com.campussphere.config.RlsContext;
import com.campussphere.model.BatchMemberResponse;
import com.campussphere.model.JoinStudyGroupRequest;
import com.campussphere.model.JoinStudyGroupByCodeRequest;
import com.campussphere.model.StudyGroupCommentRequest;
import com.campussphere.model.StudyGroupCommentResponse;
import com.campussphere.model.StudyGroupPostRequest;
import com.campussphere.model.StudyGroupPostResponse;
import com.campussphere.model.StudyGroupRequest;
import com.campussphere.model.StudyGroupResponse;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudyGroupService {
    private static final String INVITE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Set<String> GROUP_TYPES = Set.of("STUDY", "PROJECT", "EXAM_PREPARATION");
    private static final Set<String> VISIBILITIES = Set.of("OPEN", "INVITE_ONLY");

    private final JdbcTemplate jdbc;
    private final RlsContext rlsContext;

    public StudyGroupService(JdbcTemplate jdbc, RlsContext rlsContext) {
        this.jdbc = jdbc;
        this.rlsContext = rlsContext;
    }

    private static final RowMapper<StudyGroupResponse> GROUP_MAPPER = (rs, rowNum) ->
            new StudyGroupResponse(
                    rs.getObject("id", UUID.class), rs.getObject("batch_id", UUID.class),
                    rs.getString("name"), rs.getString("description"), rs.getString("group_type"),
                    rs.getString("visibility"), rs.getString("invite_code"), rs.getString("member_role"),
                    rs.getInt("member_count"), rs.getString("created_by_name"),
                    rs.getTimestamp("created_at").toInstant()
            );

    private static final RowMapper<StudyGroupPostResponse> POST_MAPPER = (rs, rowNum) ->
            new StudyGroupPostResponse(
                    rs.getObject("id", UUID.class), rs.getObject("group_id", UUID.class),
                    rs.getObject("author_id", UUID.class), rs.getString("author_name"),
                    rs.getString("content"), rs.getTimestamp("created_at").toInstant(),
                    rs.getTimestamp("updated_at").toInstant()
            );

    private static final RowMapper<StudyGroupCommentResponse> COMMENT_MAPPER = (rs, rowNum) ->
            new StudyGroupCommentResponse(
                    rs.getObject("id", UUID.class), rs.getObject("post_id", UUID.class),
                    rs.getObject("author_id", UUID.class), rs.getString("author_name"),
                    rs.getString("body"), rs.getTimestamp("created_at").toInstant()
            );

    @Transactional
    public List<StudyGroupResponse> list(Jwt jwt, UUID batchId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireBatchAccess(batchId);
        return jdbc.query(groupSelect() + """
                WHERE study_group.batch_id = ?
                  AND (study_group.visibility = 'OPEN'
                       OR mine.user_id IS NOT NULL
                       OR app_private.is_batch_admin(study_group.batch_id))
                ORDER BY study_group.created_at DESC
                """, GROUP_MAPPER, userId, batchId);
    }

    @Transactional
    public StudyGroupResponse create(Jwt jwt, UUID batchId, StudyGroupRequest request) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireBatchMember(batchId);

        String name = request.name().trim();
        String description = request.description() == null ? "" : request.description().trim();
        String type = request.groupType().trim().toUpperCase(Locale.ROOT);
        String visibility = request.visibility().trim().toUpperCase(Locale.ROOT);
        if (!GROUP_TYPES.contains(type)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a supported study group type.");
        }
        if (!VISIBILITIES.contains(visibility)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Visibility must be OPEN or INVITE_ONLY.");
        }

        UUID groupId;
        try {
            String inviteCode = newInviteCode();
            groupId = jdbc.queryForObject("""
                    INSERT INTO public.study_groups
                        (batch_id, name, description, group_type, visibility, invite_code, created_by)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    RETURNING id
                    """, (rs, rowNum) -> rs.getObject("id", UUID.class),
                    batchId, name, description, type, visibility, inviteCode, userId);
            jdbc.update("""
                    INSERT INTO public.study_group_memberships
                        (group_id, batch_id, user_id, membership_role, status)
                    VALUES (?, ?, ?, 'OWNER', 'ACTIVE')
                    """, groupId, batchId, userId);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Could not create this study group.");
        }
        return getGroup(userId, groupId);
    }

    @Transactional
    public StudyGroupResponse join(Jwt jwt, UUID groupId, JoinStudyGroupRequest request) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        String inviteCode = request == null || request.inviteCode() == null
                ? "" : request.inviteCode().trim().toUpperCase(Locale.ROOT);
        rlsContext.setStudyGroupJoinCode(inviteCode);

        UUID batchId = getGroupBatch(groupId);
        if (batchId == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Study group not found or invite code is invalid.");
        }
        requireBatchMember(batchId);

        GroupAccess access = jdbc.query("""
                SELECT visibility, invite_code FROM public.study_groups WHERE id = ?
                """, rs -> rs.next()
                ? new GroupAccess(rs.getString("visibility"), rs.getString("invite_code")) : null, groupId);
        if (access == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Study group not found.");
        }
        if ("INVITE_ONLY".equals(access.visibility()) && !access.inviteCode().equals(inviteCode)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "A valid group invite code is required.");
        }

        String existing = jdbc.query("""
                SELECT status FROM public.study_group_memberships
                WHERE group_id = ? AND user_id = ?
                """, rs -> rs.next() ? rs.getString("status") : null, groupId, userId);
        if ("ACTIVE".equals(existing)) return getGroup(userId, groupId);
        if ("LEFT".equals(existing)) {
            jdbc.update("""
                    DELETE FROM public.study_group_memberships
                    WHERE group_id = ? AND user_id = ? AND status = 'LEFT'
                    """, groupId, userId);
        }
        try {
            jdbc.update("""
                    INSERT INTO public.study_group_memberships
                        (group_id, batch_id, user_id, membership_role, status)
                    VALUES (?, ?, ?, 'MEMBER', 'ACTIVE')
                    """, groupId, batchId, userId);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Could not join this study group.");
        }
        return getGroup(userId, groupId);
    }

    @Transactional
    public StudyGroupResponse joinByInviteCode(Jwt jwt, UUID batchId, JoinStudyGroupByCodeRequest request) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireBatchMember(batchId);
        String inviteCode = request == null || request.inviteCode() == null
                ? "" : request.inviteCode().trim().toUpperCase(Locale.ROOT);
        if (inviteCode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter the study group invite code.");
        }
        rlsContext.setStudyGroupJoinCode(inviteCode);
        UUID groupId = jdbc.query("""
                SELECT id FROM public.study_groups
                WHERE batch_id = ? AND invite_code = ? AND visibility = 'INVITE_ONLY'
                """, rs -> rs.next() ? rs.getObject("id", UUID.class) : null, batchId, inviteCode);
        if (groupId == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No invite-only group matches this code in your batch.");
        }
        return join(jwt, groupId, new JoinStudyGroupRequest(inviteCode));
    }

    @Transactional
    public List<BatchMemberResponse> members(Jwt jwt, UUID groupId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireGroupMemberOrManager(groupId);
        return jdbc.query("""
                SELECT profile.user_id, profile.full_name, profile.student_id, profile.department,
                       profile.semester, membership.membership_role, membership.joined_at
                FROM public.study_group_memberships membership
                JOIN app_private.batch_member_profiles profile
                  ON profile.batch_id = membership.batch_id AND profile.user_id = membership.user_id
                WHERE membership.group_id = ? AND membership.status = 'ACTIVE'
                ORDER BY CASE membership.membership_role WHEN 'OWNER' THEN 0 ELSE 1 END, profile.full_name
                """, (rs, rowNum) -> new BatchMemberResponse(
                    rs.getObject("user_id", UUID.class), rs.getString("full_name"), rs.getString("student_id"),
                    rs.getString("department"), rs.getString("semester"), rs.getString("membership_role"),
                    rs.getTimestamp("joined_at").toInstant()
                ), groupId);
    }

    @Transactional
    public List<StudyGroupPostResponse> posts(Jwt jwt, UUID groupId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireGroupMemberOrManager(groupId);
        return jdbc.query("""
                SELECT post.id, post.group_id, post.author_id, profile.full_name AS author_name,
                       post.content, post.created_at, post.updated_at
                FROM public.study_group_posts post
                LEFT JOIN app_private.batch_member_profiles profile
                  ON profile.batch_id = post.batch_id AND profile.user_id = post.author_id
                WHERE post.group_id = ? AND post.moderation_status = 'VISIBLE'
                ORDER BY post.created_at DESC
                LIMIT 100
                """, POST_MAPPER, groupId);
    }

    @Transactional
    public StudyGroupPostResponse createPost(Jwt jwt, UUID groupId, StudyGroupPostRequest request) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireGroupMember(groupId);
        UUID batchId = getGroupBatch(groupId);
        String content = request.content().trim();
        if (content.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Write a post first.");
        UUID postId = jdbc.queryForObject("""
                INSERT INTO public.study_group_posts (group_id, batch_id, author_id, content)
                VALUES (?, ?, ?, ?)
                RETURNING id
                """, (rs, rowNum) -> rs.getObject("id", UUID.class), groupId, batchId, userId, content);
        return getPost(groupId, postId);
    }

    @Transactional
    public List<StudyGroupCommentResponse> comments(Jwt jwt, UUID groupId, UUID postId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireGroupMemberOrManager(groupId);
        requirePost(groupId, postId);
        return jdbc.query("""
                SELECT comment.id, comment.post_id, comment.author_id,
                       profile.full_name AS author_name, comment.body, comment.created_at
                FROM public.study_group_comments comment
                LEFT JOIN app_private.batch_member_profiles profile
                  ON profile.batch_id = comment.batch_id AND profile.user_id = comment.author_id
                WHERE comment.group_id = ? AND comment.post_id = ?
                  AND comment.moderation_status = 'VISIBLE'
                  AND EXISTS (SELECT 1 FROM public.study_group_posts post
                              WHERE post.id = comment.post_id AND post.group_id = comment.group_id
                                AND post.moderation_status = 'VISIBLE')
                ORDER BY comment.created_at
                """, COMMENT_MAPPER, groupId, postId);
    }

    @Transactional
    public StudyGroupCommentResponse createComment(Jwt jwt, UUID groupId, UUID postId,
                                                   StudyGroupCommentRequest request) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireGroupMember(groupId);
        UUID batchId = getGroupBatch(groupId);
        requirePost(groupId, postId);
        String body = request.body().trim();
        if (body.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Write a comment first.");
        UUID commentId = jdbc.queryForObject("""
                INSERT INTO public.study_group_comments (post_id, group_id, batch_id, author_id, body)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """, (rs, rowNum) -> rs.getObject("id", UUID.class), postId, groupId, batchId, userId, body);
        return jdbc.query("""
                SELECT comment.id, comment.post_id, comment.author_id,
                       profile.full_name AS author_name, comment.body, comment.created_at
                FROM public.study_group_comments comment
                LEFT JOIN app_private.batch_member_profiles profile
                  ON profile.batch_id = comment.batch_id AND profile.user_id = comment.author_id
                WHERE comment.id = ?
                """, rs -> rs.next() ? COMMENT_MAPPER.mapRow(rs, 0) : null, commentId);
    }

    @Transactional
    public void leave(Jwt jwt, UUID groupId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireGroupMember(groupId);
        String role = jdbc.query("""
                SELECT membership_role FROM public.study_group_memberships
                WHERE group_id = ? AND user_id = ? AND status = 'ACTIVE'
                """, rs -> rs.next() ? rs.getString("membership_role") : null, groupId, userId);
        if ("OWNER".equals(role)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The group owner cannot leave. Delete the group or transfer ownership first.");
        }
        jdbc.update("""
                DELETE FROM public.study_group_memberships
                WHERE group_id = ? AND user_id = ? AND membership_role = 'MEMBER'
                """, groupId, userId);
    }

    @Transactional
    public void delete(Jwt jwt, UUID groupId) {
        UUID userId = authenticatedUser(jwt);
        rlsContext.apply(userId);
        requireGroupManager(groupId);
        jdbc.update("DELETE FROM public.study_groups WHERE id = ?", groupId);
    }

    private String groupSelect() {
        return """
                SELECT study_group.id, study_group.batch_id, study_group.name, study_group.description,
                       study_group.group_type, study_group.visibility,
                       CASE WHEN mine.membership_role = 'OWNER'
                                  OR app_private.is_batch_admin(study_group.batch_id)
                            THEN study_group.invite_code ELSE NULL END AS invite_code,
                       COALESCE(mine.membership_role, 'NOT_JOINED') AS member_role,
                       app_private.study_group_member_count(study_group.id) AS member_count,
                       creator.full_name AS created_by_name, study_group.created_at
                FROM public.study_groups study_group
                LEFT JOIN public.study_group_memberships mine
                  ON mine.group_id = study_group.id AND mine.user_id = ? AND mine.status = 'ACTIVE'
                LEFT JOIN app_private.batch_member_profiles creator
                  ON creator.batch_id = study_group.batch_id AND creator.user_id = study_group.created_by
                """;
    }

    private StudyGroupResponse getGroup(UUID userId, UUID groupId) {
        List<StudyGroupResponse> rows = jdbc.query(groupSelect() + " WHERE study_group.id = ?",
                GROUP_MAPPER, userId, groupId);
        if (rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Study group not found.");
        return rows.getFirst();
    }

    private StudyGroupPostResponse getPost(UUID groupId, UUID postId) {
        List<StudyGroupPostResponse> rows = jdbc.query("""
                SELECT post.id, post.group_id, post.author_id, profile.full_name AS author_name,
                       post.content, post.created_at, post.updated_at
                FROM public.study_group_posts post
                LEFT JOIN app_private.batch_member_profiles profile
                  ON profile.batch_id = post.batch_id AND profile.user_id = post.author_id
                WHERE post.group_id = ? AND post.id = ?
                """, POST_MAPPER, groupId, postId);
        if (rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found.");
        return rows.getFirst();
    }

    private UUID getGroupBatch(UUID groupId) {
        return jdbc.query("""
                SELECT batch_id FROM public.study_groups WHERE id = ?
                """, rs -> rs.next() ? rs.getObject("batch_id", UUID.class) : null, groupId);
    }

    private void requirePost(UUID groupId, UUID postId) {
        Integer count = jdbc.queryForObject("SELECT count(*) FROM public.study_group_posts WHERE id = ? AND group_id = ? AND moderation_status = 'VISIBLE'",
                Integer.class, postId, groupId);
        if (count == null || count == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found.");
    }

    private void requireBatchAccess(UUID batchId) {
        Boolean allowed = jdbc.queryForObject(
                "SELECT app_private.is_batch_member(?) OR app_private.is_batch_admin(?)",
                Boolean.class, batchId, batchId);
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Join this batch before browsing its study groups.");
        }
    }

    private void requireBatchMember(UUID batchId) {
        Boolean allowed = jdbc.queryForObject("SELECT app_private.is_batch_member(?)", Boolean.class, batchId);
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only active batch members can create or join study groups.");
        }
    }

    private void requireGroupMember(UUID groupId) {
        Boolean allowed = jdbc.queryForObject("SELECT app_private.is_study_group_member(?)", Boolean.class, groupId);
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Join this study group to view its discussions.");
        }
    }

    private void requireGroupMemberOrManager(UUID groupId) {
        Boolean allowed = jdbc.queryForObject(
                "SELECT app_private.is_study_group_member(?) OR app_private.can_manage_study_group(?)",
                Boolean.class, groupId, groupId);
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Join this study group or hold a batch moderation role to view its discussions.");
        }
    }

    private void requireGroupManager(UUID groupId) {
        Boolean allowed = jdbc.queryForObject("SELECT app_private.can_manage_study_group(?)", Boolean.class, groupId);
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the group owner or batch administrator can remove this group.");
        }
    }

    private UUID authenticatedUser(Jwt jwt) {
        try { return rlsContext.userIdFromSubject(jwt.getSubject()); }
        catch (IllegalArgumentException exception) {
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
    
    private record GroupAccess(String visibility, String inviteCode) { }
}
