/**
 * RECORD: UsernameRecoveryRequest
 * PURPOSE: Accepts only a registered email address or mobile number to look up a username.
 * OOP CONCEPTS: Immutable record component encapsulates the submitted lookup value.
 * INTERACTION: AuthController passes this DTO to RecoveryService, which queries UserRepository.
 * WHY IT EXISTS: Keeps recovery input separate from the stored account entity and API response.
 * বাংলা: শুধু নিবন্ধিত email বা mobile দিয়ে username খোঁজার request।
 */
package com.emergency.management.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


public record UsernameRecoveryRequest(
        @NotBlank @Size(max = 254) String registeredEmailOrMobile) {
}
