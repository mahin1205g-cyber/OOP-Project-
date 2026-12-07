/**
 * RECORD: TeamActiveAssignmentResponse
 * PURPOSE: Shows an emergency currently assigned to a rescue team in the admin management view.
 * OOP CONCEPTS: Immutable API projection encapsulates only fields needed to show current workload.
 * INTERACTION: RescueTeamManagementService maps active EmergencyCase rows into this record.
 * WHY IT EXISTS: Admins need to view current team assignments, not only a workload number.
 * বাংলা: admin team card-এ বর্তমানে বরাদ্দ emergency-এর তথ্য দেখায়।
 */
package com.emergency.management.rescue.dto;

import com.emergency.management.emergency.domain.EmergencyPriority;
import com.emergency.management.emergency.domain.EmergencyStatus;
import java.time.Instant;

public record TeamActiveAssignmentResponse(Long emergencyId, String title, EmergencyStatus status,
                                           EmergencyPriority priority, Instant submittedAt) {
}
