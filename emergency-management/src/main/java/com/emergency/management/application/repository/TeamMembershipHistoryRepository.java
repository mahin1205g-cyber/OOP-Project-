/**
 * INTERFACE: TeamMembershipHistoryRepository
 * PURPOSE: Defines durable membership audit storage and team history ordering.
 * OOP CONCEPTS: Repository abstraction separates audit-writing workflows from database details.
 * INTERACTION: Join approval and leader membership management save events through this interface.
 * WHY IT EXISTS: Membership removals and approvals must remain auditable.
 * বাংলা: team membership-এর audit history সংরক্ষণ ও পড়ার abstraction।
 */
package com.emergency.management.application.repository;

import com.emergency.management.application.domain.TeamMembershipHistory;
import com.emergency.management.rescue.domain.RescueTeam;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamMembershipHistoryRepository extends JpaRepository<TeamMembershipHistory, Long> {
    List<TeamMembershipHistory> findAllByTeamOrderByPerformedAtDesc(RescueTeam team);
}
