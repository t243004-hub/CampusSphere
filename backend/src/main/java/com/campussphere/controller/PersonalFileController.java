package com.campussphere.controller;

import java.util.List;
import java.util.UUID;

import com.campussphere.model.PersonalFileRequest;
import com.campussphere.model.PersonalFileResponse;
import com.campussphere.model.PersonalFileUsageResponse;
import com.campussphere.service.PersonalFileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/personal-files")
public class PersonalFileController {
    private final PersonalFileService service;

    public PersonalFileController(PersonalFileService service) {
        this.service = service;
    }

    @GetMapping
    public List<PersonalFileResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return service.list(jwt);
    }

    @GetMapping("/usage")
    public PersonalFileUsageResponse usage(@AuthenticationPrincipal Jwt jwt) {
        return service.usage(jwt);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PersonalFileResponse create(@AuthenticationPrincipal Jwt jwt,
                                       @Valid @RequestBody PersonalFileRequest request) {
        return service.create(jwt, request);
    }

    @DeleteMapping("/{fileId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID fileId) {
        service.delete(jwt, fileId);
    }
}
