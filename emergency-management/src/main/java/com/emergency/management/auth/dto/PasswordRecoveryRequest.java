/**
 * RECORD: PasswordRecoveryRequest
 * PURPOSE: Accepts the username, registered email/mobile, and replacement password for recovery.
 * OOP CONCEPTS: Record components encapsulate immutable request data; validation methods enforce confirmation.
 * INTERACTION: AuthController passes this DTO to RecoveryService, which matches the identity and BCrypt-hashes
 * the replacement password.
 * WHY IT EXISTS: Keeps public recovery input separate from the stored account entity; it never accepts a role or NID.
 * বাংলা: নিবন্ধিত username/contact মিললে নতুন password সেট করার request।
 */
package com.emergency.management.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


public record PasswordRecoveryRequest(
        @NotBlank @Size(max = 40) String registeredUsername,
        @NotBlank @Size(max = 254) String registeredEmailOrMobile,
        @NotBlank @Pattern(regexp = "(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{10,72}") String newPassword,
        @NotBlank @Size(min = 10, max = 72) String confirmPassword) {

    @AssertTrue(message = "Password and confirmation must match.")
    public boolean isPasswordConfirmationValid() {
        return newPassword != null && newPassword.equals(confirmPassword);
    }
}
