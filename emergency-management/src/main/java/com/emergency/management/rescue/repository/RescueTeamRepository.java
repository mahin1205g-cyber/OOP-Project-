/**
 * INTERFACE: RescueTeamRepository
 * PURPOSE: Abstracts team persistence, availability counts, and pessimistic locking.
 * OOP CONCEPTS: Abstraction allows service code to depend on a contract, not database implementation.
 * INTERACTION: Team-management and assignment services query or lock teams through this interface.
 * WHY IT EXISTS: Team existence and eligibility must be checked server-side before assignment.
 * বাংলা: RescueTeam database access ও eligible দল খোঁজার interface।
 */
package com.emergency.management.rescue.repository;

import com.emergency.management.rescue.domain.RescueTeam;
import com.emergency.management.rescue.domain.TeamAvailabilityStatus;
import com.emergency.management.rescue.domain.TeamLifecycleStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Collection;


public interface RescueTeamRepository extends JpaRepository<RescueTeam, Long> {
    List<RescueTeam> findAllByEligibleTrueOrderByDistrictAscNameAsc();
    List<RescueTeam> findAllByActiveTrueOrderByDistrictAscNameAsc();
    List<RescueTeam> findAllByOrderByIdAsc();
    List<RescueTeam> findAllByTeamStatusInOrderByDistrictAscNameAsc(Collection<TeamLifecycleStatus> statuses);
    Optional<RescueTeam> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
    long countByActiveTrue();
    long countByActiveTrueAndAvailabilityStatus(TeamAvailabilityStatus availabilityStatus);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select team from RescueTeam team where team.id = :id")
    Optional<RescueTeam> findByIdForUpdate(@Param("id") Long id);
}
