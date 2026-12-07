/**
 * RECORD: TeamAssignmentHistoryResponse
 * PURPOSE: Projects one audit event for a team's assignment, reassignment, or cancellation history.
 * OOP CONCEPTS: The record provides immutable encapsulation and copies safe scalar values instead of exposing
 * entity associations.
 * INTERACTION: EmergencyAssignmentService maps AssignmentHistory rows for the ADMIN-only team history route.
 * WHY IT EXISTS: Administrators need to audit when a team received or lost an emergency and which admin acted.
 * বাংলা: কোন admin কখন team-এর assignment বদলেছেন তার নিরাপদ history projection।
 */
package com.emergency.management.rescue.dto;

import com.emergency.management.assignment.domain.AssignmentAction;
import java.time.Instant;

public record TeamAssignmentHistoryResponse(Long id, Long emergencyId, AssignmentAction action,
                                            String teamName, String previousTeamName,
                                            String adminUsername, Instant performedAt) {
}
