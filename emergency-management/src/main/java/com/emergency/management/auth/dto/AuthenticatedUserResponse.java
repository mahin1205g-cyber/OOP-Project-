/**
 * RECORD: AuthenticatedUserResponse
 * PURPOSE: Exposes only safe account summary fields after authentication.
 * OOP CONCEPTS: Immutable record encapsulates a projection separate from the persistent entity.
 * INTERACTION: AuthService builds it from AppUser and includes it in AuthTokenResponse.
 * WHY IT EXISTS: Password hashes and internal entity relationships never go to the browser.
 * বাংলা: password hash ছাড়া নিরাপদ account তথ্য frontend-এ পাঠায়।
 */
package com.emergency.management.auth.dto;

import com.emergency.management.user.Role;


public record AuthenticatedUserResponse(Long id, String username, String fullName, Role role,
                                        boolean teamLeader) {
}
