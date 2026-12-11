package com.campussphere.repository;

import java.util.UUID;
import com.campussphere.model.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, UUID> { }