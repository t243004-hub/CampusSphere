package com.campussphere.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.UUID;

import com.campussphere.config.RlsContext;
import com.campussphere.model.StudyGroupReportRequest;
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
class StudyGroupModerationServiceAuthorizationTest {
    private static final UUID USER_ID = UUID.fromString("fa04f4e6-0ba7-4895-a1c0-abd029f37b48");
    private static final UUID GROUP_ID = UUID.fromString("11111111-1111-4111-8111-111111111111");
    private static final UUID POST_ID = UUID.fromString("22222222-2222-4222-8222-222222222222");

    @Mock private JdbcTemplate jdbc;
    @Mock private RlsContext rlsContext;
    @Mock private Jwt jwt;
    private StudyGroupModerationService service;

    @BeforeEach
    void setUp() {
        service = new StudyGroupModerationService(jdbc, rlsContext);
        when(jwt.getSubject()).thenReturn(USER_ID.toString());
        when(rlsContext.userIdFromSubject(USER_ID.toString())).thenReturn(USER_ID);
    }

    @Test
    void ordinaryMemberCannotReadModerationQueue() {
        when(jdbc.queryForObject("SELECT app_private.can_manage_study_group(?)", Boolean.class, GROUP_ID))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.list(jwt, GROUP_ID));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void nonMemberCannotSubmitAReport() {
        when(jdbc.queryForObject("SELECT app_private.is_study_group_member(?)", Boolean.class, GROUP_ID))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.report(jwt, GROUP_ID, POST_ID,
                        new StudyGroupReportRequest(null, "SPAM", "Repeated unwanted links")));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }
}
