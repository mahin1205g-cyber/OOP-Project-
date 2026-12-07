/**
 * RECORD: EligibleRescueMemberResponse
 * PURPOSE: Exposes safe profile details for an enabled rescue account with no active team membership.
 * OOP CONCEPTS: The record provides immutable encapsulation and explicitly projects approved account fields, hiding
 * the JPA entity and password.
 * INTERACTION: TeamLeaderService maps eligible AppUser objects into this response for the member selector.
 * WHY IT EXISTS: Leaders need to choose an existing account without receiving credentials or persistence internals.
 * বাংলা: যোগ্য rescue account বাছাইয়ের জন্য password ছাড়া নিরাপদ profile তথ্য দেয়।
 */
package com.emergency.management.application.dto;

public record EligibleRescueMemberResponse(Long userId, String username, String fullName,
                                           String email, String mobileNumber) {
}
