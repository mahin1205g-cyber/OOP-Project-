/**
 * CLASS: AuthController
 * PURPOSE: Exposes authentication, citizen registration, and verified recovery HTTP endpoints.
 * OOP CONCEPTS: Encapsulation keeps business logic in injected services; DTO composition isolates HTTP data.
 * INTERACTION: Delegates credentials to AuthService and recovery state to RecoveryService.
 * WHY IT EXISTS: Frontend forms need real, validated backend endpoints and clear delivery status.
 * বাংলা: login, citizen registration ও recovery API route প্রকাশ করে।
 */
package com.emergency.management.auth.controller;

import com.emergency.management.auth.dto.AuthTokenResponse;
import com.emergency.management.auth.dto.LoginRequest;
import com.emergency.management.auth.dto.PasswordRecoveryRequest;
import com.emergency.management.auth.dto.RecoveryStatusResponse;
import com.emergency.management.auth.dto.RecoveryTokenRequest;
import com.emergency.management.auth.dto.RegisterCitizenRequest;
import com.emergency.management.auth.dto.ResetPasswordRequest;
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
    public ResponseEntity<RecoveryStatusResponse> requestPasswordRecovery(
            @Valid @RequestBody PasswordRecoveryRequest request) {
        RecoveryStatusResponse response = recoveryService.requestPasswordReset(request);
        return ResponseEntity.status(response.deliveryConfigured() ? HttpStatus.ACCEPTED : HttpStatus.SERVICE_UNAVAILABLE)
                .body(response);
    }

    @PostMapping("/recover/username")
    public ResponseEntity<RecoveryStatusResponse> requestUsernameRecovery(
            @Valid @RequestBody UsernameRecoveryRequest request) {
        RecoveryStatusResponse response = recoveryService.requestUsernameRecovery(request);
        return ResponseEntity.status(response.deliveryConfigured() ? HttpStatus.ACCEPTED : HttpStatus.SERVICE_UNAVAILABLE)
                .body(response);
    }

    @PostMapping("/recover/password/confirm")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        recoveryService.resetPassword(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/recover/username/confirm")
    public UsernameRecoveryResponse confirmUsernameRecovery(@Valid @RequestBody RecoveryTokenRequest request) {
        return recoveryService.confirmUsernameRecovery(request.token());
    }
}
