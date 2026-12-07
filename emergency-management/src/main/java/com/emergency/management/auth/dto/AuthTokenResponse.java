/**
 * RECORD: AuthTokenResponse
 * PURPOSE: Returns a signed bearer token and safe authenticated user summary.
 * OOP CONCEPTS: Immutable response encapsulates the token and composes AuthenticatedUserResponse.
 * INTERACTION: AuthService creates it after Spring Security validates stored credentials.
 * WHY IT EXISTS: The client can make authenticated API calls without receiving account secrets.
 * বাংলা: সফল login-এর token ও নিরাপদ user summary একত্রে দেয়।
 */
package com.emergency.management.auth.dto;


public record AuthTokenResponse(String accessToken, String tokenType, long expiresInSeconds,
                                AuthenticatedUserResponse user) {
}
