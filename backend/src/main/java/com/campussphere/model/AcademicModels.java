package com.campussphere.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AcademicModels {
    private AcademicModels() { }

    public record UniversityRequest(
            @NotBlank @Size(max = 180) String name,
            @NotBlank @Size(max = 90) @Pattern(regexp = "[a-z0-9]+([a-z0-9-]*[a-z0-9])?")
                    String slug,
            @Size(min = 2, max = 2) String countryCode
    ) { }

    public record DepartmentRequest(
            @NotNull UUID universityId,
            @NotBlank @Size(max = 30) String code,
            @NotBlank @Size(max = 180) String name,
            @Size(max = 2000) String description
    ) { }

    public record DepartmentAdministratorRequest(@NotNull UUID userId) { }

    public record ProgramRequest(
            @NotNull UUID departmentId,
            @NotBlank @Size(max = 40) String code,
            @NotBlank @Size(max = 180) String name,
            @NotBlank @Size(max = 40) String degreeLevel,
            Integer durationSemesters
    ) { }

    public record TermRequest(
            @NotNull UUID departmentId,
            UUID programId,
            @NotBlank @Size(max = 20) String academicYear,
            @NotBlank @Size(max = 80) String termName,
            Integer semesterNumber,
            LocalDate startsOn,
            LocalDate endsOn,
            @NotBlank @Size(max = 20) String status
    ) { }

    public record CourseRequest(
            @NotNull UUID departmentId,
            @NotBlank @Size(max = 40) String code,
            @NotBlank @Size(max = 180) String title,
            @NotNull BigDecimal credits,
            @Size(max = 4000) String description
    ) { }

    public record OfferingRequest(
            @NotNull UUID academicTermId,
            @NotNull UUID courseId,
            @NotBlank @Size(max = 30) String sectionCode,
            @Size(max = 160) String instructorName,
            Integer capacity
    ) { }

    public record AcademicCommunityRequest(
            @NotBlank @Size(max = 160) String name,
            @Size(max = 2000) String description
    ) { }

    public record CourseEnrollmentRequest(@NotNull UUID batchId) { }
}
