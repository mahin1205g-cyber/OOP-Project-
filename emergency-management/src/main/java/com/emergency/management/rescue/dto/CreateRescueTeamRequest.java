/**
 * RECORD: CreateRescueTeamRequest
 * PURPOSE: Validates the name and home district for a new inactive rescue team.
 * OOP CONCEPTS: Immutable request encapsulation separates HTTP input from the RescueTeam entity.
 * INTERACTION: AdminRescueTeamController passes it to RescueTeamManagementService.
 * WHY IT EXISTS: Draft teams can be created without inventing member accounts or activating an incomplete unit.
 * বাংলা: admin-এর দেওয়া নাম ও জেলা দিয়ে inactive team তৈরির input।
 */
package com.emergency.management.rescue.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateRescueTeamRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 100) String district) {
}
