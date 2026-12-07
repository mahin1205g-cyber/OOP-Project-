/**
 * RECORD: AppointTeamLeaderRequest
 * PURPOSE: Selects a real membership row as a rescue-team leader.
 * OOP CONCEPTS: Immutable DTO encapsulates the selected ID; it never supplies a role, team or actor identity.
 * INTERACTION: AdminTeamLeaderService verifies the member belongs to the path team's active membership.
 * WHY IT EXISTS: Only an authenticated Admin can appoint leaders; the frontend cannot appoint by role claims.
 * বাংলা: team-এর active membership থেকে leader বাছাই করে; actor ID server নির্ধারণ করে।
 */
package com.emergency.management.application.dto;

import jakarta.validation.constraints.NotNull;

public record AppointTeamLeaderRequest(@NotNull Long memberId) { }
