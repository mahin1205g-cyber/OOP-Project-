/**
 * INTERFACE: TeamJoinApplicationRepository
 * PURPOSE: Defines team-scoped join request queries and locked leader review lookup.
 * OOP CONCEPTS: Abstraction lets the workflow express persistence needs without coupling to SQL code.
 * INTERACTION: TeamJoinApplicationService scopes every query to the authenticated leader's own team.
 * WHY IT EXISTS: A leader must not review applications sent to another team.
 * বাংলা: নিজ team-এর join application পড়া ও row lock করার repository।
 */
package com.emergency.management.application.repository;

import com.emergency.management.application.domain.ApplicationStatus;
import com.emergency.management.application.domain.TeamJoinApplication;
import com.emergency.management.rescue.domain.RescueTeam;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TeamJoinApplicationRepository extends JpaRepository<TeamJoinApplication, Long> {
    List<TeamJoinApplication> findAllByTeamAndStatusOrderBySubmittedAtAsc(RescueTeam team, ApplicationStatus status);
    boolean existsByTeamAndEmailIgnoreCaseAndStatus(RescueTeam team, String email, ApplicationStatus status);
    boolean existsByUsernameIgnoreCaseAndStatus(String username, ApplicationStatus status);
    boolean existsByEmailIgnoreCaseAndStatus(String email, ApplicationStatus status);
    boolean existsByMobileNumberAndStatus(String mobileNumber, ApplicationStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select application from TeamJoinApplication application where application.id = :id")
    Optional<TeamJoinApplication> findByIdForUpdate(@Param("id") Long id);
}
