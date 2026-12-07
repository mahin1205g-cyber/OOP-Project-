/**
 * RECORD: RegisterCitizenRequest
 * PURPOSE: Validates the public citizen registration form; it deliberately has no role or NID field.
 * OOP CONCEPTS: Encapsulation uses immutable request components; validation annotations declare input rules.
 * INTERACTION: AuthController passes validated data to AuthService, which always creates CITIZEN accounts.
 * WHY IT EXISTS: Public registration must not create ADMIN or RESCUE_TEAM accounts.
 * বাংলা: NID ও role ছাড়া শুধু নাগরিক account registration-এর request।
 */
package com.emergency.management.auth.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


public record RegisterCitizenRequest(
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
