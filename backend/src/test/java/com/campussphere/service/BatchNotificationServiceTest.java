package com.campussphere.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;

import com.campussphere.config.RlsContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;

@ExtendWith(MockitoExtension.class)
class BatchNotificationServiceTest {
    private static final UUID USER_ID = UUID.fromString("fa04f4e6-0ba7-4895-a1c0-abd029f37b48");

    @Mock private JdbcTemplate jdbc;
    @Mock private RlsContext rlsContext;
    @Mock private Jwt jwt;

    private BatchNotificationService service;

    @BeforeEach
    void setUp() {
        service = new BatchNotificationService(jdbc, rlsContext);
        when(jwt.getSubject()).thenReturn(USER_ID.toString());
        when(rlsContext.userIdFromSubject(USER_ID.toString())).thenReturn(USER_ID);
    }

    @Test
    void markAllReadIsScopedToAuthenticatedStudent() {
        when(jdbc.update(anyString(), eq(USER_ID))).thenReturn(3);

        assertEquals(3, service.markAllRead(jwt));

        verify(rlsContext).apply(USER_ID);
        verify(jdbc).update(
                org.mockito.ArgumentMatchers.contains("WHERE user_id = ? AND read_at IS NULL"),
                eq(USER_ID)
        );
    }
}
