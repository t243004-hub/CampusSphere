package com.campussphere.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.UUID;
import com.campussphere.config.RlsContext;
import com.campussphere.model.StudyGroupRequest;
import com.campussphere.model.JoinStudyGroupByCodeRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class StudyGroupServiceAuthorizationTest {
    private static final UUID USER_ID = UUID.fromString("fa04f4e6-0ba7-4895-a1c0-abd029f37b48");
    private static final UUID BATCH_ID = UUID.fromString("1c9d1bdb-6cb0-49e9-b1bd-2f2d8725d4ee");

    @Mock private JdbcTemplate jdbc;
    @Mock private RlsContext rlsContext;
    @Mock private Jwt jwt;
    private StudyGroupService service;

    @BeforeEach
    void setUp() {
        service = new StudyGroupService(jdbc, rlsContext);
        when(jwt.getSubject()).thenReturn(USER_ID.toString());
        when(rlsContext.userIdFromSubject(USER_ID.toString())).thenReturn(USER_ID);
    }

    @Test
    void nonMemberCannotCreateStudyGroup() {
        when(jdbc.queryForObject("SELECT app_private.is_batch_member(?)", Boolean.class, BATCH_ID))
                .thenReturn(false);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.create(jwt, BATCH_ID, new StudyGroupRequest("DSP Study Circle", "", "STUDY", "OPEN")));
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void nonMemberCannotJoinPrivateGroupByInviteCode() {
        when(jdbc.queryForObject("SELECT app_private.is_batch_member(?)", Boolean.class, BATCH_ID))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.joinByInviteCode(jwt, BATCH_ID, new JoinStudyGroupByCodeRequest("ABCDE23456")));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void nonMemberCannotReadGroupPosts() {
        UUID groupId = UUID.fromString("11111111-1111-4111-8111-111111111111");
        when(jdbc.queryForObject(
                "SELECT app_private.is_study_group_member(?) OR app_private.can_manage_study_group(?)",
                Boolean.class, groupId, groupId)).thenReturn(false);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.posts(jwt, groupId));
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void batchModeratorCanReadGroupPostsWithoutMembership() {
        UUID groupId = UUID.fromString("11111111-1111-4111-8111-111111111111");
        when(jdbc.queryForObject(
                "SELECT app_private.is_study_group_member(?) OR app_private.can_manage_study_group(?)",
                Boolean.class, groupId, groupId)).thenReturn(true);
        assertDoesNotThrow(() -> service.posts(jwt, groupId));
    }
}
