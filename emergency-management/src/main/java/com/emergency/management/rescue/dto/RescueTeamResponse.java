/**
 * RECORD: RescueTeamResponse
 * PURPOSE: Exposes available team information, selected leader, members, and workload to ADMIN assignment UI.
 * OOP CONCEPTS: Immutable projection encapsulates only the authorized team data; its member list is composition.
 * INTERACTION: EmergencyAssignmentService maps eligible teams and RescueTeamMember accounts into this record.
 * WHY IT EXISTS: Admins must be able to compare real team capacity before assignment.
 * বাংলা: assignment-এর আগে admin বাস্তব team, leader, সদস্য ও workload দেখে।
 */
package com.emergency.management.rescue.dto;

import java.util.List;

public record RescueTeamResponse(Long id, String name, String district, String availabilityStatus,
                                 Long leaderMemberId, String leaderName,
                                 long activeAssignmentCount, List<RescueTeamMemberResponse> members) {
}
