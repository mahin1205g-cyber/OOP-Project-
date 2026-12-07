/**
 * RECORD: LoginRequest
 * PURPOSE: Carries login credentials and the role tab selected for the UI experience.
 * OOP CONCEPTS: Encapsulation uses immutable values; Role is a typed enum rather than arbitrary input.
 * INTERACTION: AuthService authenticates the stored account and only compares the selected tab afterward.
 * WHY IT EXISTS: A selected frontend role never becomes an authorization source.
 * বাংলা: login তথ্য নেয়, কিন্তু role database-এর account থেকেই যাচাই হয়।
 */
package com.emergency.management.auth.dto;

import com.emergency.management.user.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


public record LoginRequest(
        @NotBlank String usernameOrEmail,
        @NotBlank String password,
        @NotNull Role selectedRole) {
}
