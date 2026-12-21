package com.campussphere.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.UUID;

import com.campussphere.config.RlsContext;
import com.campussphere.model.AcademicModels.CourseRequest;
import com.campussphere.model.AcademicModels.DepartmentRequest;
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
class AcademicServiceAuthorizationTest {
    private static final UUID STUDENT_ID =
            UUID.fromString("fa04f4e6-0ba7-4895-a1c0-abd029f37b48");
    private static final UUID UNIVERSITY_ID =
            UUID.fromString("11111111-1111-4111-8111-111111111111");
    private static final UUID DEPARTMENT_ID =
            UUID.fromString("22222222-2222-4222-8222-222222222222");

    @Mock private JdbcTemplate jdbc;
    @Mock private RlsContext rlsContext;
    @Mock private Jwt jwt;

    private AcademicService service;

    @BeforeEach
    void setUp() {
        service = new AcademicService(jdbc, rlsContext);
        when(jwt.getSubject()).thenReturn(STUDENT_ID.toString());
        when(rlsContext.userIdFromSubject(STUDENT_ID.toString())).thenReturn(STUDENT_ID);
    }

    @Test
    void ordinaryStudentCannotCreateUniversityDepartment() {
        when(jdbc.queryForObject("SELECT app_private.is_academic_platform_admin()", Boolean.class))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createDepartment(jwt,
                        new DepartmentRequest(UNIVERSITY_ID, "ETE",
                                "Electronic and Telecommunication Engineering", ""))
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void ordinaryStudentCannotCreateDepartmentCourse() {
        when(jdbc.queryForObject(
                "SELECT app_private.can_manage_academic_department(?)",
                Boolean.class,
                DEPARTMENT_ID
        )).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createCourse(jwt,
                        new CourseRequest(DEPARTMENT_ID, "ETE-3521",
                                "Digital Signal Processing", BigDecimal.valueOf(3), ""))
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }
}
