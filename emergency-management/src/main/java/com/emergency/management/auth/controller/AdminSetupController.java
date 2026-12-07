/**
 * CLASS: AdminSetupController
 * PURPOSE: Publishes the one-time public setup status and first-ADMIN creation endpoint.
 * OOP CONCEPTS: Encapsulation limits this class to HTTP mapping; constructor-based dependency injection supplies AdminAccountService;
 * validated DTOs isolate untrusted website input from persistence entities.
 * INTERACTION: The React setup page reads status and submits identity/password fields; the service assigns ADMIN.
 * WHY IT EXISTS: A fresh deployment needs its first administrator without terminal bootstrap credentials.
 * বাংলা: website থেকে একবার প্রথম Admin তৈরির নিরাপদ API প্রকাশ করে।
 */
package com.emergency.management.auth.controller;

import com.emergency.management.application.dto.AdminAccountResponse;
import com.emergency.management.application.dto.AdminSetupStatusResponse;
import com.emergency.management.application.dto.CreateAdminAccountRequest;
import com.emergency.management.application.service.AdminAccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/admin-setup")
public class AdminSetupController {
    private final AdminAccountService adminAccountService;

    public AdminSetupController(AdminAccountService adminAccountService) {
        this.adminAccountService = adminAccountService;
    }

    @GetMapping
    public AdminSetupStatusResponse status() {
        return adminAccountService.setupStatus();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminAccountResponse createFirstAdmin(@Valid @RequestBody CreateAdminAccountRequest request) {
        return adminAccountService.createFirstAdmin(request);
    }
}
