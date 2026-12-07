/**
 * RECORD: TeamJoinApplicationRequest
 * PURPOSE: Validates a join request for one selected team and the prospective member account.
 * OOP CONCEPTS: Immutable record encapsulates request data; declarative constraints protect the service boundary.
 * INTERACTION: PublicApplicationController submits it; only the selected team leader can approve it.
 * WHY IT EXISTS: Rescue access and membership are granted only after a leader's decision.
 * বাংলা: নির্দিষ্ট team-এ যোগ দেওয়ার আবেদন ও ভবিষ্যৎ RESCUE_TEAM account-এর তথ্য।
 */
package com.emergency.management.application.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record TeamJoinApplicationRequest(
        @NotNull Long teamId,
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Pattern(regexp = "[A-Za-z0-9._-]{3,40}") String username,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Pattern(regexp = "(?:\\+?8801[3-9][0-9]{8}|01[3-9][0-9]{8})") String mobileNumber,
        @NotBlank @Pattern(regexp = "(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{10,72}") String password,
        @NotBlank @Size(min = 10, max = 72) String confirmPassword,
        @NotBlank @Size(min = 10, max = 2000) String reason) {
    @AssertTrue(message = "Password and confirmation must match.")
    public boolean isPasswordConfirmationValid() { return password != null && password.equals(confirmPassword); }
}
