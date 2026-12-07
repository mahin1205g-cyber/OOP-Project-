/**
 * RECORD: ResetPasswordRequest
 * PURPOSE: Validates a new strong password against a recovery token and confirmation.
 * OOP CONCEPTS: Immutable data encapsulates only submitted values; constraints declare validation rules.
 * INTERACTION: RecoveryService verifies the token, hashes the password, and consumes the token.
 * WHY IT EXISTS: Password reset must be time-limited, one-use, and never accept plaintext persistence.
 * বাংলা: যাচাইকৃত token দিয়ে শক্তিশালী নতুন password সেট করে।
 */
package com.emergency.management.auth.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


public record ResetPasswordRequest(
        @NotBlank String token,
        @NotBlank @Pattern(regexp = "(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{10,72}") String newPassword,
        @NotBlank @Size(min = 10, max = 72) String confirmPassword) {

    @AssertTrue(message = "Password and confirmation must match.")
    public boolean isPasswordConfirmationValid() {
        return newPassword != null && newPassword.equals(confirmPassword);
    }
}
