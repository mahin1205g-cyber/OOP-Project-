/**
 * RECORD: CreateAdminAccountRequest
 * PURPOSE: Validates website input for first-admin setup and authenticated Admin Dashboard account creation.
 * OOP CONCEPTS: The immutable record encapsulates validated fields; it has no role field, so services choose ADMIN.
 * INTERACTION: AdminSetupController and AdminAccountController pass it to AdminAccountService.
 * WHY IT EXISTS: Public clients can request only the approved ADMIN creation workflows, never choose a role.
 * বাংলা: website-এর admin form-এর যাচাইকৃত তথ্য রাখে; client role নির্ধারণ করতে পারে না।
 */
package com.emergency.management.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateAdminAccountRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Pattern(regexp = "[A-Za-z0-9._-]{3,40}") String username,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Pattern(regexp = "(?:\\+?8801[3-9][0-9]{8}|01[3-9][0-9]{8})") String mobileNumber,
        @NotBlank @Pattern(regexp = "(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{10,72}") String password,
        @NotBlank @Size(min = 10, max = 72) String confirmPassword) {
    @AssertTrue(message = "Password and confirmation must match.")
    public boolean isPasswordConfirmationValid() {
        return password != null && password.equals(confirmPassword);
    }
}
