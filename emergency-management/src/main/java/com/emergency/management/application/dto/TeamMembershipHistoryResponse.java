/**
 * RECORD: TeamMembershipHistoryResponse
 * PURPOSE: Exposes safe membership audit events including the actor and timestamp.
 * OOP CONCEPTS: The record provides immutable encapsulation and projects team-member/actor display data without
 * serializing JPA entities.
 * INTERACTION: TeamMembershipHistoryService maps persisted audit events for Admins and the team's own leader.
 * WHY IT EXISTS: Membership changes must remain reviewable after a member leaves.
 * বাংলা: member পরিবর্তনের action, actor ও সময়ের safe history দেখায়।
 */
package com.emergency.management.application.dto;

import com.emergency.management.application.domain.MembershipHistoryAction;
import java.time.Instant;

public record TeamMembershipHistoryResponse(Long id, Long memberId, String memberName, String username,
        MembershipHistoryAction action, String performedBy, Instant performedAt, String note) { }
