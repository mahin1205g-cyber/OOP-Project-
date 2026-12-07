/**
 * INTERFACE: AssignmentHistoryRepository
 * PURPOSE: Provides read access to persisted assignment audit rows.
 * OOP CONCEPTS: Abstraction separates audit use from the generated Spring Data implementation.
 * INTERACTION: AdminEmergencyController uses the repository through the assignment service.
 * WHY IT EXISTS: The UI and tests can verify the actor, action, team, and timestamp.
 * বাংলা: Assignment history সংরক্ষণ ও পড়ার repository abstraction।
 */
package com.emergency.management.assignment.repository;

import com.emergency.management.assignment.domain.AssignmentHistory;
import com.emergency.management.emergency.domain.EmergencyCase;
import com.emergency.management.rescue.domain.RescueTeam;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface AssignmentHistoryRepository extends JpaRepository<AssignmentHistory, Long> {
    List<AssignmentHistory> findAllByEmergencyOrderByPerformedAtDesc(EmergencyCase emergency);

    @Query("select history from AssignmentHistory history where history.team = :team "
            + "or history.previousTeam = :team order by history.performedAt desc")
    List<AssignmentHistory> findAllByTeamParticipationOrderByPerformedAtDesc(@Param("team") RescueTeam team);
}
