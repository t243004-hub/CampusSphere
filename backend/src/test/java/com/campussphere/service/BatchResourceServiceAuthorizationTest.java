package com.campussphere.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.UUID;

import com.campussphere.config.RlsContext;
import com.campussphere.model.BatchCourseRequest;
import com.campussphere.model.BatchMaterialRequest;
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
class BatchResourceServiceAuthorizationTest {
    private static final UUID STUDENT_ID = UUID.fromString("fa04f4e6-0ba7-4895-a1c0-abd029f37b48");
    private static final UUID BATCH_ID = UUID.fromString("1c9d1bdb-6cb0-49e9-b1bd-2f2d8725d4ee");
    private static final UUID COURSE_ID = UUID.fromString("22222222-2222-4222-8222-222222222222");
    private static final UUID MATERIAL_ID = UUID.fromString("33333333-3333-4333-8333-333333333333");

    @Mock
    private JdbcTemplate jdbc;

    @Mock
    private RlsContext rlsContext;

    @Mock
    private Jwt jwt;

    private BatchResourceService service;

    @BeforeEach
    void setUp() {
        service = new BatchResourceService(jdbc, rlsContext);
        when(jwt.getSubject()).thenReturn(STUDENT_ID.toString());
        when(rlsContext.userIdFromSubject(STUDENT_ID.toString())).thenReturn(STUDENT_ID);
    }

    @Test
    void ordinaryStudentCannotCreateBatchCourse() {
        when(jdbc.queryForObject(
                "SELECT app_private.can_manage_batch(?)",
                Boolean.class,
                BATCH_ID
        )).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createCourse(
                        jwt,
                        BATCH_ID,
                        new BatchCourseRequest("ETE-3521", "Digital Signal Processing", "")
                )
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void ordinaryStudentCannotPublishBatchMaterial() {
        when(jdbc.queryForObject(
                "SELECT app_private.can_manage_batch(?)",
                Boolean.class,
                BATCH_ID
        )).thenReturn(false);

        BatchMaterialRequest request = new BatchMaterialRequest(
                COURSE_ID,
                "Lecture notes",
                "Lecture Notes",
                "",
                "notes.pdf",
                "application/pdf",
                1024L,
                BATCH_ID + "/" + COURSE_ID + "/" + MATERIAL_ID + "/notes.pdf"
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createMaterial(jwt, BATCH_ID, request)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void nonMemberCannotBrowseBatchCourseMaterials() {
        String membershipCheck =
                "SELECT app_private.is_batch_member(?) OR app_private.is_batch_admin(?)\n";
        when(jdbc.queryForObject(
                eq(membershipCheck),
                eq(Boolean.class),
                eq(BATCH_ID),
                eq(BATCH_ID)
        )).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.listMaterials(jwt, BATCH_ID)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }
}
