package com.campussphere.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import com.campussphere.config.RlsContext;
import com.campussphere.model.PersonalCalendarEventRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class PersonalCalendarServiceAuthorizationTest {
    private static final UUID USER_ID =
            UUID.fromString("fa04f4e6-0ba7-4895-a1c0-abd029f37b48");
    private static final UUID EVENT_ID =
            UUID.fromString("44444444-4444-4444-8444-444444444444");

    @Mock private JdbcTemplate jdbc;
    @Mock private RlsContext rlsContext;
    @Mock private Jwt jwt;
    private PersonalCalendarService service;

    @BeforeEach
    void setUp() {
        service = new PersonalCalendarService(jdbc, rlsContext);
        when(jwt.getSubject()).thenReturn(USER_ID.toString());
        when(rlsContext.userIdFromSubject(USER_ID.toString())).thenReturn(USER_ID);
    }

    @Test
    void listUsesAuthenticatedOwnerScope() {
        when(jdbc.query(anyString(), org.mockito.ArgumentMatchers.<RowMapper<?>>any(), eq(USER_ID)))
                .thenReturn(List.of());

        assertEquals(List.of(), service.list(jwt));
        org.mockito.Mockito.verify(rlsContext).apply(USER_ID);
    }

    @Test
    void userCannotUpdateAnotherAccountsEvent() {
        when(jdbc.update(
                org.mockito.ArgumentMatchers.contains("WHERE id = ? AND user_id = ?"),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), eq(EVENT_ID), eq(USER_ID)
        )).thenReturn(0);
        PersonalCalendarEventRequest request = new PersonalCalendarEventRequest(
                "Exam preparation", "Study plan", LocalDate.of(2026, 12, 25),
                LocalTime.of(9, 0), LocalTime.of(10, 0), "", "STUDY");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.update(jwt, EVENT_ID, request));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void rejectsInvalidTimeRangeBeforeWriting() {
        PersonalCalendarEventRequest request = new PersonalCalendarEventRequest(
                "Exam", "", LocalDate.of(2026, 12, 25),
                LocalTime.of(11, 0), LocalTime.of(9, 0), "", "EXAM");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.create(jwt, request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void userCannotDeleteAnotherAccountsEvent() {
        when(jdbc.update(org.mockito.ArgumentMatchers.contains("DELETE FROM public.personal_calendar_events"),
                eq(EVENT_ID), eq(USER_ID))).thenReturn(0);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.delete(jwt, EVENT_ID));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}
