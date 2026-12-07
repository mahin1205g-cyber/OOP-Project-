/**
 * RECORD: AdminAccountResponse
 * PURPOSE: Exposes safe account summary fields to equal-permission ADMIN dashboards.
 * OOP CONCEPTS: Immutable projection prevents direct serialization of AppUser credentials.
 * INTERACTION: AdminAccountService maps persisted ADMIN accounts into this restricted response.
 * WHY IT EXISTS: The dashboard can confirm account creation without exposing password hashes.
 * বাংলা: password hash ছাড়া admin account-এর নিরাপদ সারাংশ দেখায়।
 */
package com.emergency.management.application.dto;

import com.emergency.management.user.Role;

public record AdminAccountResponse(Long id, String username, String fullName, String email,
        String mobileNumber, Role role, boolean enabled) { }
