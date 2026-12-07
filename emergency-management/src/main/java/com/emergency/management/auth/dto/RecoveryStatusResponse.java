/**
 * RECORD: RecoveryStatusResponse
 * PURPOSE: Returns a non-enumerating recovery status without confirming whether an account exists.
 * OOP CONCEPTS: Immutable record keeps the public response separate from internal account data.
 * INTERACTION: RecoveryService returns it to AuthController for both username and password recovery.
 * WHY IT EXISTS: An unauthenticated caller must not learn account existence from response content.
 * বাংলা: recovery response-এ account আছে কি না তা প্রকাশ করে না।
 */
package com.emergency.management.auth.dto;


public record RecoveryStatusResponse(String message, boolean deliveryConfigured) {
}
