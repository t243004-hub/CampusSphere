package com.campussphere.service;

import java.util.List;
import java.util.UUID;
import com.campussphere.config.RlsContext;
import com.campussphere.model.NoteRequest;
import com.campussphere.model.NoteResponse;
import com.campussphere.model.PersonalNote;
import com.campussphere.repository.PersonalNoteRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PersonalNoteService {
    private final PersonalNoteRepository notes;
    private final RlsContext rlsContext;

    public PersonalNoteService(PersonalNoteRepository notes, RlsContext rlsContext) {
        this.notes = notes;
        this.rlsContext = rlsContext;
    }

    @Transactional
    public List<NoteResponse> list(Jwt jwt) {
        UUID userId = rlsContext.userIdFromSubject(jwt.getSubject());
        rlsContext.apply(userId);
        return notes.findAllByUserIdOrderByUpdatedAtDesc(userId).stream().map(NoteResponse::from).toList();
    }

    @Transactional
    public NoteResponse create(Jwt jwt, NoteRequest request) {
        UUID userId = rlsContext.userIdFromSubject(jwt.getSubject());
        rlsContext.apply(userId);
        PersonalNote note = notes.save(new PersonalNote(userId, request.title().trim(),
                request.courseCode().trim().toUpperCase(), request.body()));
        return NoteResponse.from(note);
    }

    @Transactional
    public NoteResponse update(Jwt jwt, UUID noteId, NoteRequest request) {
        UUID userId = rlsContext.userIdFromSubject(jwt.getSubject());
        rlsContext.apply(userId);
        PersonalNote note = notes.findByIdAndUserId(noteId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found."));
        note.update(request.title().trim(), request.courseCode().trim().toUpperCase(), request.body());
        return NoteResponse.from(notes.save(note));
    }

    @Transactional
    public void delete(Jwt jwt, UUID noteId) {
        UUID userId = rlsContext.userIdFromSubject(jwt.getSubject());
        rlsContext.apply(userId);
        PersonalNote note = notes.findByIdAndUserId(noteId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found."));
        notes.delete(note);
    }
}