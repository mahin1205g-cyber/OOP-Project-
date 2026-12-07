/**
 * RECORD: UsernameRecoveryRequest
 * PURPOSE: Accepts a full name and registered contact to look up a username.
 * OOP CONCEPTS: Immutable record components encapsulate the submitted lookup values.
 * INTERACTION: AuthController passes this DTO to RecoveryService, which queries UserRepository.
 * WHY IT EXISTS: Keeps recovery input separate from the stored account entity and API response.
 * বাংলা: পূর্ণ নাম ও নিবন্ধিত contact দিয়ে username খোঁজার request।
 */
package com.emergency.management.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


public record UsernameRecoveryRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Size(max = 254) String registeredEmailOrMobile) {
}
