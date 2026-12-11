package com.campussphere.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import com.campussphere.model.PersonalNote;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonalNoteRepository extends JpaRepository<PersonalNote, UUID> {
    List<PersonalNote> findAllByUserIdOrderByUpdatedAtDesc(UUID userId);
    Optional<PersonalNote> findByIdAndUserId(UUID id, UUID userId);
}