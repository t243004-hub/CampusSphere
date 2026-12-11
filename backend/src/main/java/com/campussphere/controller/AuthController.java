package com.campussphere.controller;

import com.campussphere.model.StudentProfileResponse;
import com.campussphere.service.StudentProfileService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final StudentProfileService profiles;
    public AuthController(StudentProfileService profiles) { this.profiles = profiles; }

    @GetMapping("/me")
    public StudentProfileResponse me(@AuthenticationPrincipal Jwt jwt) {
        return profiles.getOrCreate(jwt);
    }
}