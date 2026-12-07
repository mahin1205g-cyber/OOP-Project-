/**
 * RECORD: AddExistingTeamMemberRequest
 * PURPOSE: Identifies a registered rescue account that an appointed leader wants to add to their own team.
 * OOP CONCEPTS: Immutable record encapsulates client input; validation limits the id to a positive value.
 * INTERACTION: TeamLeaderController passes this request to TeamLeaderService, which reloads and validates the user
 * against the authenticated leader's team before changing membership.
 * WHY IT EXISTS: A client ID is only a lookup hint and cannot grant a role or team by itself.
 * বাংলা: leader-এর নিজের দলে যুক্ত করার জন্য আগে থেকে থাকা rescue account-এর ID নেয়।
 */
package com.emergency.management.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddExistingTeamMemberRequest(@NotNull @Positive Long userId) {
}
