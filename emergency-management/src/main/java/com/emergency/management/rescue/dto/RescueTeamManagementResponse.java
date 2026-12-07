/**
 * RECORD: RescueTeamManagementResponse
 * PURPOSE: Presents one team, its operational state, leader, real members, current assignments, and workload.
 * OOP CONCEPTS: The record provides immutable encapsulation and composes member/assignment response values while
 * keeping the API projection separate from persistent entities.
 * INTERACTION: RescueTeamManagementService builds it from RescueTeam, RescueTeamMember, AppUser, and emergencies.
 * WHY IT EXISTS: The admin needs current capacity and assignment context to manage teams safely.
 * বাংলা: team, leader, members, availability ও workload-এর admin view।
 */
package com.emergency.management.rescue.dto;

import com.emergency.management.rescue.domain.TeamAvailabilityStatus;
import com.emergency.management.rescue.domain.TeamLifecycleStatus;
import java.util.List;

public record RescueTeamManagementResponse(Long id, String name, String district, String description,
                                           boolean active, boolean eligible, TeamLifecycleStatus teamStatus,
                                           int activeMemberCount, int memberLimit,
                                           TeamAvailabilityStatus availabilityStatus,
                                           Long leaderMemberId, String leaderName,
                                           long activeAssignmentCount,
                                           List<RescueTeamMemberResponse> members,
                                           List<TeamActiveAssignmentResponse> activeAssignments) {
}
