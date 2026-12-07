/**
 * RECORD: TeamActivationRequest
 * PURPOSE: Carries an admin's team activation choice and selected leader membership ID.
 * OOP CONCEPTS: Immutable DTO encapsulation keeps the HTTP contract separate from domain transitions.
 * INTERACTION: RescueTeamManagementService validates the leader against members already linked to the team.
 * WHY IT EXISTS: A team cannot be activated without five members and a real selected leader.
 * বাংলা: activation request-এ leader member ID দেয়; service team membership যাচাই করে।
 */
package com.emergency.management.rescue.dto;

import jakarta.validation.constraints.NotNull;

public record TeamActivationRequest(@NotNull Boolean active, Long leaderMemberId) {
}
