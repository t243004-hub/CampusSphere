package com.campussphere.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;

import com.campussphere.config.RlsContext;
import com.campussphere.model.BatchAnnouncementRequest;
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
class BatchAnnouncementManagementAuthorizationTest {
    private static final UUID STUDENT_ID =
            UUID.fromString("fa04f4e6-0ba7-4895-a1c0-abd029f37b48");
    private static final UUID BATCH_ID =
            UUID.fromString("1c9d1bdb-6cb0-49e9-b1bd-2f2d8725d4ee");
    private static final UUID ANNOUNCEMENT_ID =
            UUID.fromString("33333333-3333-4333-8333-333333333333");

    @Mock private JdbcTemplate jdbc;
    @Mock private RlsContext rlsContext;
    @Mock private Jwt jwt;
    private BatchCommunityService service;

    @BeforeEach
    void setUp() {
        service = new BatchCommunityService(jdbc, rlsContext);
        when(jwt.getSubject()).thenReturn(STUDENT_ID.toString());
        when(rlsContext.userIdFromSubject(STUDENT_ID.toString())).thenReturn(STUDENT_ID);
    }

    @Test
    void ordinaryStudentCannotEditBatchAnnouncement() {
        when(jdbc.queryForObject(
                "SELECT app_private.can_manage_batch(?)", Boolean.class, BATCH_ID))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.updateAnnouncement(jwt, BATCH_ID, ANNOUNCEMENT_ID,
                        new BatchAnnouncementRequest("Updated title", "Class", "", null,
                                null, null, "", "")));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(jdbc, never()).update(org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.<Object>any());
    }

    @Test
    void ordinaryStudentCannotCancelBatchAnnouncement() {
        when(jdbc.queryForObject(
                "SELECT app_private.can_manage_batch(?)", Boolean.class, BATCH_ID))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.cancelAnnouncement(jwt, BATCH_ID, ANNOUNCEMENT_ID));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(jdbc, never()).update(org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.<Object>any());
    }
}
