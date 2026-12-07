/**
 * INTERFACE: EmergencyRepository
 * PURPOSE: Abstracts emergency persistence and ownership-scoped queries.
 * OOP CONCEPTS: Abstraction lets services use a repository contract while Spring provides its implementation.
 * INTERACTION: EmergencyReportService, EmergencyAssignmentService, and RescueProgressService depend on it.
 * WHY IT EXISTS: Team and citizen visibility must be enforced in database queries and services.
 * বাংলা: EmergencyCase সংরক্ষণ ও মালিকানা অনুযায়ী খোঁজার interface।
 */
package com.emergency.management.emergency.repository;

import com.emergency.management.emergency.domain.EmergencyCase;
import com.emergency.management.emergency.domain.EmergencyStatus;
import com.emergency.management.rescue.domain.RescueTeam;
import com.emergency.management.user.AppUser;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface EmergencyRepository extends JpaRepository<EmergencyCase, Long> {
    List<EmergencyCase> findAllByCitizenOrderBySubmittedAtDesc(AppUser citizen);
    List<EmergencyCase> findAllByAssignedTeamOrderBySubmittedAtDesc(RescueTeam assignedTeam);
    List<EmergencyCase> findAllByOrderBySubmittedAtDesc();
    Optional<EmergencyCase> findBySubmissionKey(UUID submissionKey);
    long countByAssignedTeamAndStatusIn(RescueTeam assignedTeam, List<EmergencyStatus> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select emergency from EmergencyCase emergency where emergency.id = :id")
    Optional<EmergencyCase> findByIdForUpdate(@Param("id") Long id);
}
