package com.campussphere.controller;

import com.campussphere.model.StudentProfileResponse;
import com.campussphere.model.StudentProfileUpdateRequest;
import com.campussphere.service.StudentProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final StudentProfileService profiles;

    public AuthController(StudentProfileService profiles) {
        this.profiles = profiles;
    }

    @GetMapping("/me")
    public StudentProfileResponse me(@AuthenticationPrincipal Jwt jwt) {
        return profiles.getOrCreate(jwt);
    }

    @PatchMapping("/me")
    public StudentProfileResponse updateMe(@AuthenticationPrincipal Jwt jwt,
                                           @Valid @RequestBody StudentProfileUpdateRequest request) {
        try {
            return profiles.updateFullName(jwt, request);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, exception.getMessage());
        }
    }
}
