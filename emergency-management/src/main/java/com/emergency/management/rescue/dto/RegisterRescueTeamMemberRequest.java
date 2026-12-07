/**
 * RECORD: RegisterRescueTeamMemberRequest
 * PURPOSE: Validates account details that an administrator uses to register a rescue member.
 * OOP CONCEPTS: Immutable DTO encapsulation and declarative validation protect the service boundary.
 * INTERACTION: RescueTeamManagementService creates a RESCUE_TEAM AppUser with BCrypt and links its membership.
 * WHY IT EXISTS: Team members need real secure accounts; public registration cannot assign the RESCUE_TEAM role.
 * বাংলা: admin-এর মাধ্যমে বাস্তব rescue account নিবন্ধনের validated input।
 */
package com.emergency.management.rescue.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRescueTeamMemberRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Pattern(regexp = "[A-Za-z0-9._-]{3,40}") String username,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Pattern(regexp = "(?:\\+?8801[0-9]{9}|01[0-9]{9})") String mobileNumber,
        @NotBlank @Pattern(regexp = "(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{10,72}") String password) {
}
