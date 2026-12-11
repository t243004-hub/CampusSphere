package com.campussphere.controller;

import java.util.List;
import java.util.UUID;
import com.campussphere.model.TaskRequest;
import com.campussphere.model.TaskResponse;
import com.campussphere.service.PersonalTaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
public class PersonalTaskController {
    private final PersonalTaskService service;
    public PersonalTaskController(PersonalTaskService service) { this.service = service; }

    @GetMapping
    public List<TaskResponse> list(@AuthenticationPrincipal Jwt jwt) { return service.list(jwt); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody TaskRequest request) {
        return service.create(jwt, request);
    }

    @PutMapping("/{id}")
    public TaskResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                               @Valid @RequestBody TaskRequest request) {
        return service.update(jwt, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        service.delete(jwt, id);
    }
}