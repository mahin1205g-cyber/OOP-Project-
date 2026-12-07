/**
 * RECORD: TeamAvailabilityRequest
 * PURPOSE: Carries an admin-selected AVAILABLE or UNAVAILABLE state for an active team.
 * OOP CONCEPTS: Immutable request encapsulation uses the TeamAvailabilityStatus enum for type safety.
 * INTERACTION: RescueTeamManagementService rejects BUSY because the assignment lifecycle controls that state.
 * WHY IT EXISTS: Admin availability controls cannot override active emergency workload.
 * বাংলা: active team-কে available/unavailable করার validated request।
 */
package com.emergency.management.rescue.dto;

import com.emergency.management.rescue.domain.TeamAvailabilityStatus;
import jakarta.validation.constraints.NotNull;

public record TeamAvailabilityRequest(@NotNull TeamAvailabilityStatus status) {
}
