package com.campussphere.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import java.util.UUID;

import com.campussphere.config.RlsContext;
import com.campussphere.model.PersonalFileRequest;
import com.campussphere.model.PersonalFileUsageResponse;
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
class PersonalFileServiceAuthorizationTest {
    private static final UUID STUDENT_ID =
            UUID.fromString("fa04f4e6-0ba7-4895-a1c0-abd029f37b48");
    private static final UUID OTHER_STUDENT_ID =
            UUID.fromString("62b8d01e-22fe-4be3-93dc-5b8d8006d5ed");
    private static final UUID FILE_ID =
            UUID.fromString("33333333-3333-4333-8333-333333333333");

    @Mock private JdbcTemplate jdbc;
    @Mock private RlsContext rlsContext;
    @Mock private Jwt jwt;

    private PersonalFileService service;

    @BeforeEach
    void setUp() {
        service = new PersonalFileService(jdbc, rlsContext);
        when(jwt.getSubject()).thenReturn(STUDENT_ID.toString());
        when(rlsContext.userIdFromSubject(STUDENT_ID.toString())).thenReturn(STUDENT_ID);
    }

    @Test
    void usageIsScopedToTheAuthenticatedStudent() {
        PersonalFileUsageResponse expected =
                new PersonalFileUsageResponse(2, 1024L, 262144000L, 262142976L, 0.0);
        when(jdbc.queryForObject(anyString(), any(RowMapper.class), eq(STUDENT_ID)))
                .thenReturn(expected);

        PersonalFileUsageResponse result = service.usage(jwt);

        assertNotNull(result);
        assertEquals(expected, result);
        verify(rlsContext).apply(STUDENT_ID);
        verify(jdbc).queryForObject(
                org.mockito.ArgumentMatchers.contains("WHERE owner_id = ?"),
                any(RowMapper.class), eq(STUDENT_ID));
    }

    @Test
    void studentCannotCreateMetadataForAnotherUsersStoragePath() {
        PersonalFileRequest request = new PersonalFileRequest(
                FILE_ID, "lecture-notes.pdf", "application/pdf", 1024L,
                "Lecture Notes", "", OTHER_STUDENT_ID + "/" + FILE_ID + "/lecture-notes.pdf"
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.create(jwt, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void unsupportedFileTypesAreRejectedBeforeMetadataWrite() {
        PersonalFileRequest request = new PersonalFileRequest(
                FILE_ID, "program.exe", "application/octet-stream", 1024L,
                "Personal Document", "", STUDENT_ID + "/" + FILE_ID + "/program.exe"
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.create(jwt, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void filesLargerThanTwentyFiveMegabytesAreRejected() {
        PersonalFileRequest request = new PersonalFileRequest(
                FILE_ID, "large-file.pdf", "application/pdf", 26L * 1024L * 1024L,
                "Personal Document", "", STUDENT_ID + "/" + FILE_ID + "/large-file.pdf"
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.create(jwt, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void unsafeFileNamesCannotEscapeThePersonalStorageFolder() {
        PersonalFileRequest request = new PersonalFileRequest(
                FILE_ID, "../escape.pdf", "application/pdf", 1024L,
                "Personal Document", "",
                STUDENT_ID + "/" + FILE_ID + "/../escape.pdf"
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.create(jwt, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }
}
