package com.campussphere.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import com.campussphere.model.PersonalTask;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonalTaskRepository extends JpaRepository<PersonalTask, UUID> {
    List<PersonalTask> findAllByUserIdOrderByUpdatedAtDesc(UUID userId);
    Optional<PersonalTask> findByIdAndUserId(UUID id, UUID userId);
}