/**
 * CLASS: AdminAccountController
 * PURPOSE: Exposes Admin Dashboard endpoints for listing and creating equal-permission ADMIN accounts.
 * OOP CONCEPTS: Encapsulation keeps HTTP routing separate from policy; constructor-based dependency injection supplies the service;
 * method security restricts every route to the ADMIN role.
 * INTERACTION: Delegates validated requests to AdminAccountService, which assigns Role.ADMIN server-side.
 * WHY IT EXISTS: Existing admins need a protected way to create additional administrator accounts.
 * বাংলা: authenticated Admin-দের account তৈরি ও তালিকা দেখার API দেয়।
 */
package com.emergency.management.application.controller;

import com.emergency.management.application.dto.AdminAccountResponse;
import com.emergency.management.application.dto.CreateAdminAccountRequest;
import com.emergency.management.application.service.AdminAccountService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/accounts")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAccountController {
    private final AdminAccountService adminAccountService;

    public AdminAccountController(AdminAccountService adminAccountService) {
        this.adminAccountService = adminAccountService;
    }

    @GetMapping
    public List<AdminAccountResponse> listAdmins() {
        return adminAccountService.listAdmins();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminAccountResponse createAdmin(@Valid @RequestBody CreateAdminAccountRequest request) {
        return adminAccountService.createAdminForCurrentAdmin(request);
    }
}
