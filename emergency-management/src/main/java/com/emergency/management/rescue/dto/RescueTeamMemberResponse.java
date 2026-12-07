/**
 * RECORD: RescueTeamMemberResponse
 * PURPOSE: Exposes safe account and membership details to the admin team-management screen.
 * OOP CONCEPTS: Immutable projection encapsulates fields without ever exposing the password hash.
 * INTERACTION: RescueTeamManagementService maps RescueTeamMember and AppUser into this admin-only view.
 * WHY IT EXISTS: Authorized reviewers need real member status without receiving credential data.
 * বাংলা: admin-এর জন্য সদস্যের safe তথ্য দেখায়; password প্রকাশ করে না।
 */
package com.emergency.management.rescue.dto;

public record RescueTeamMemberResponse(Long id, Long userId, String username, String fullName,
                                       String email, String mobileNumber, boolean active,
                                       boolean teamLeader) {
}
