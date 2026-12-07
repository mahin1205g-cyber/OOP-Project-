/**
 * CLASS: AuthController
 * PURPOSE: Exposes authentication, citizen registration, and account recovery HTTP endpoints.
 * OOP CONCEPTS: Encapsulation keeps business logic in services; constructor-based dependency injection supplies
 * AuthService and RecoveryService; DTOs isolate HTTP input/output from entities.
 * INTERACTION: Delegates login and registration to AuthService and recovery to RecoveryService.
 * WHY IT EXISTS: Keeps HTTP routing separate from authentication and recovery business rules.
 * বাংলা: login, citizen registration ও recovery API route প্রকাশ করে।
 */
package com.emergency.management.auth.controller;

import com.emergency.management.auth.dto.AuthTokenResponse;
import com.emergency.management.auth.dto.LoginRequest;
import com.emergency.management.auth.dto.PasswordRecoveryRequest;
import com.emergency.management.auth.dto.RegisterCitizenRequest;
import com.emergency.management.auth.dto.UsernameRecoveryRequest;
import com.emergency.management.auth.dto.UsernameRecoveryResponse;
import com.emergency.management.auth.service.AuthService;
import com.emergency.management.auth.service.RecoveryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final RecoveryService recoveryService;

    public AuthController(AuthService authService, RecoveryService recoveryService) {
        this.authService = authService;
        this.recoveryService = recoveryService;
    }

    @PostMapping("/login")
    public AuthTokenResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register/citizen")
    public ResponseEntity<AuthTokenResponse> registerCitizen(@Valid @RequestBody RegisterCitizenRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerCitizen(request));
    }

    @PostMapping("/recover/password")
    public ResponseEntity<Void> requestPasswordRecovery(
            @Valid @RequestBody PasswordRecoveryRequest request) {
        recoveryService.recoverPassword(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/recover/username")
    public UsernameRecoveryResponse requestUsernameRecovery(
            @Valid @RequestBody UsernameRecoveryRequest request) {
        return recoveryService.recoverUsername(request);
    }
}
