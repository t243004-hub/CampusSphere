package com.campussphere.controller;

import java.util.List;
import java.util.UUID;

import com.campussphere.model.PersonalCalendarEventRequest;
import com.campussphere.model.PersonalCalendarEventResponse;
import com.campussphere.service.PersonalCalendarService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/calendar/events")
public class PersonalCalendarController {
    private final PersonalCalendarService service;

    public PersonalCalendarController(PersonalCalendarService service) {
        this.service = service;
    }

    @GetMapping
    public List<PersonalCalendarEventResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return service.list(jwt);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PersonalCalendarEventResponse create(@AuthenticationPrincipal Jwt jwt,
                                                 @Valid @RequestBody PersonalCalendarEventRequest request) {
        return service.create(jwt, request);
    }

    @PutMapping("/{eventId}")
    public PersonalCalendarEventResponse update(@AuthenticationPrincipal Jwt jwt,
                                                  @PathVariable UUID eventId,
                                                  @Valid @RequestBody PersonalCalendarEventRequest request) {
        return service.update(jwt, eventId, request);
    }

    @DeleteMapping("/{eventId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID eventId) {
        service.delete(jwt, eventId);
    }
}
