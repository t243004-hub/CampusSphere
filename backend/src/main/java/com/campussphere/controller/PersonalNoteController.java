package com.campussphere.controller;

import java.util.List;
import java.util.UUID;
import com.campussphere.model.NoteRequest;
import com.campussphere.model.NoteResponse;
import com.campussphere.service.PersonalNoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notes")
public class PersonalNoteController {
    private final PersonalNoteService service;
    public PersonalNoteController(PersonalNoteService service) { this.service = service; }

    @GetMapping
    public List<NoteResponse> list(@AuthenticationPrincipal Jwt jwt) { return service.list(jwt); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NoteResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody NoteRequest request) {
        return service.create(jwt, request);
    }

    @PutMapping("/{id}")
    public NoteResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                               @Valid @RequestBody NoteRequest request) {
        return service.update(jwt, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        service.delete(jwt, id);
    }
}