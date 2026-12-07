/**
 * RECORD: AssignmentHistoryResponse
 * PURPOSE: Shows an audit event's action, rescue team, admin username, and time.
 * OOP CONCEPTS: The record provides immutable encapsulation and copies only approved scalar values instead of
 * exposing JPA associations.
 * INTERACTION: EmergencyAssignmentService maps persisted AssignmentHistory rows into this record.
 * WHY IT EXISTS: Admins and tests can audit assignment ownership changes.
 * বাংলা: assignment history-তে action, দল, admin ও সময় নিরাপদভাবে দেখায়।
 */
package com.emergency.management.assignment.dto;

import com.emergency.management.assignment.domain.AssignmentAction;
import java.time.Instant;


public record AssignmentHistoryResponse(Long id, AssignmentAction action, String teamName,
                                        String teamDistrict, String previousTeamName, String previousTeamDistrict,
                                        String adminUsername, Instant performedAt) {
}
