/**
 * RECORD: UsernameRecoveryResponse
 * PURPOSE: Returns only the username matched by the submitted recovery details.
 * OOP CONCEPTS: Immutable response projection avoids exposing or serializing the AppUser entity.
 * INTERACTION: RecoveryService creates this response after querying UserRepository.
 * WHY IT EXISTS: Provides the minimal data needed by the username recovery screen.
 * বাংলা: মিলে যাওয়া account-এর username-টুকু response-এ দেয়।
 */
package com.emergency.management.auth.dto;


public record UsernameRecoveryResponse(String username) {
}
