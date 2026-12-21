package com.campussphere.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.UUID;

import com.campussphere.config.RlsContext;
import com.campussphere.model.StudyGroupAttachmentRequest;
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
class StudyGroupAttachmentServiceAuthorizationTest {
    private static final UUID USER_ID = UUID.fromString("fa04f4e6-0ba7-4895-a1c0-abd029f37b48");
    private static final UUID GROUP_ID = UUID.fromString("11111111-1111-4111-8111-111111111111");
    private static final UUID POST_ID = UUID.fromString("22222222-2222-4222-8222-222222222222");

    @Mock private JdbcTemplate jdbc;
    @Mock private RlsContext rlsContext;
    @Mock private Jwt jwt;
    private StudyGroupAttachmentService service;

    @BeforeEach
    void setUp() {
        service = new StudyGroupAttachmentService(jdbc, rlsContext);
        when(jwt.getSubject()).thenReturn(USER_ID.toString());
        when(rlsContext.userIdFromSubject(USER_ID.toString())).thenReturn(USER_ID);
    }

    @Test
    void nonMemberCannotListAttachments() {
        when(jdbc.queryForObject(
                "SELECT app_private.is_study_group_member(?) OR app_private.can_manage_study_group(?)",
                Boolean.class, GROUP_ID, GROUP_ID)).thenReturn(false);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.list(jwt, GROUP_ID, POST_ID));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void batchModeratorCanListAttachmentsWithoutGroupMembership() {
        when(jdbc.queryForObject(
                "SELECT app_private.is_study_group_member(?) OR app_private.can_manage_study_group(?)",
                Boolean.class, GROUP_ID, GROUP_ID)).thenReturn(true);
        when(jdbc.queryForObject("""
                SELECT count(*) FROM public.study_group_posts
                WHERE id = ? AND group_id = ? AND moderation_status = 'VISIBLE'
                """, Integer.class, POST_ID, GROUP_ID)).thenReturn(1);

        assertDoesNotThrow(() -> service.list(jwt, GROUP_ID, POST_ID));
    }

    @Test
    void metadataCannotBeRegisteredWithoutUploadedPrivateObject() {
        when(jdbc.queryForObject("SELECT app_private.is_study_group_member(?)", Boolean.class, GROUP_ID))
                .thenReturn(true);
        when(jdbc.queryForObject("""
                SELECT count(*) FROM public.study_group_posts
                WHERE id = ? AND group_id = ? AND moderation_status = 'VISIBLE'
                """, Integer.class, POST_ID, GROUP_ID)).thenReturn(1);
        when(jdbc.queryForObject(
                org.mockito.ArgumentMatchers.contains("FROM storage.objects"),
                eq(Integer.class),
                eq(GROUP_ID + "/" + POST_ID + "/" + USER_ID
                        + "/33333333-3333-4333-8333-333333333333/lecture.pdf"),
                eq(USER_ID.toString()),
                eq(1024L))).thenReturn(0);
        StudyGroupAttachmentRequest request = new StudyGroupAttachmentRequest(
                UUID.fromString("33333333-3333-4333-8333-333333333333"),
                "lecture.pdf", "application/pdf", 1024L,
                GROUP_ID + "/" + POST_ID + "/" + USER_ID
                        + "/33333333-3333-4333-8333-333333333333/lecture.pdf"
        );

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.create(jwt, GROUP_ID, POST_ID, request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void nonMemberCannotRegisterAnAttachment() {
        when(jdbc.queryForObject("SELECT app_private.is_study_group_member(?)", Boolean.class, GROUP_ID))
                .thenReturn(false);
        StudyGroupAttachmentRequest request = new StudyGroupAttachmentRequest(
                UUID.fromString("33333333-3333-4333-8333-333333333333"),
                "lecture.pdf", "application/pdf", 1024L,
                GROUP_ID + "/" + POST_ID + "/" + USER_ID
                        + "/33333333-3333-4333-8333-333333333333/lecture.pdf"
        );

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.create(jwt, GROUP_ID, POST_ID, request));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }
}
