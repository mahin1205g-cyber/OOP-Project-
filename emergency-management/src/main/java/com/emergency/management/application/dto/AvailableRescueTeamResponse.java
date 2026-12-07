/**
 * RECORD: AvailableRescueTeamResponse
 * PURPOSE: Gives public applicants only the information needed to choose an open rescue team.
 * OOP CONCEPTS: Immutable projection separates public data from the RescueTeam persistence entity.
 * INTERACTION: RescueTeamApplicationService maps eligible, non-full teams to it.
 * WHY IT EXISTS: Team join applicants must not receive member contact or emergency assignment data.
 * বাংলা: public team chooser-এ সীমিত team তথ্য দেখায়, member private data নয়।
 */
package com.emergency.management.application.dto;

import com.emergency.management.rescue.domain.TeamLifecycleStatus;

public record AvailableRescueTeamResponse(Long id, String name, String district,
        TeamLifecycleStatus status, int activeMembers, int memberLimit) { }
