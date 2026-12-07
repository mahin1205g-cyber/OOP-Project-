/**
 * RECORD: RecoveryTokenRequest
 * PURPOSE: Carries a one-time token from a verified recovery link.
 * OOP CONCEPTS: Encapsulation uses an immutable token-only request value.
 * INTERACTION: RecoveryService hashes and validates the token before returning any account information.
 * WHY IT EXISTS: Usernames are not returned until ownership of the registered email is verified.
 * বাংলা: যাচাইকৃত recovery link-এর token server-এ পাঠায়।
 */
package com.emergency.management.auth.dto;

import jakarta.validation.constraints.NotBlank;


public record RecoveryTokenRequest(@NotBlank String token) {
}
