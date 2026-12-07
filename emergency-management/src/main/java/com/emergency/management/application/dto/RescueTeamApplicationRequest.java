/**
 * RECORD: RescueTeamApplicationRequest
 * PURPOSE: Validates the proposed rescue team, its first leader account and application reason.
 * OOP CONCEPTS: Immutable record encapsulates client input; validation annotations reject incomplete proposals.
 * INTERACTION: PublicApplicationController submits it to RescueTeamApplicationService for persisted review.
 * WHY IT EXISTS: Team and leader creation must happen only after an admin approves this application.
 * বাংলা: rescue team গঠন ও প্রস্তাবিত leader-এর account review করার request।
 */
package com.emergency.management.application.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RescueTeamApplicationRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Pattern(regexp = "[A-Za-z0-9._-]{3,40}") String username,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Pattern(regexp = "(?:\\+?8801[3-9][0-9]{8}|01[3-9][0-9]{8})") String mobileNumber,
        @NotBlank @Pattern(regexp = "(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{10,72}") String password,
        @NotBlank @Size(min = 10, max = 72) String confirmPassword,
        @NotBlank @Size(min = 10, max = 2000) String reason,
        @NotBlank @Size(min = 3, max = 100) String proposedTeamName,
        @NotBlank @Size(max = 100) String district,
        @NotBlank @Size(min = 10, max = 2000) String teamDescription,
        @NotBlank @Size(min = 3, max = 1000) String leaderInformation) {
    @AssertTrue(message = "Password and confirmation must match.")
    public boolean isPasswordConfirmationValid() { return password != null && password.equals(confirmPassword); }
}
