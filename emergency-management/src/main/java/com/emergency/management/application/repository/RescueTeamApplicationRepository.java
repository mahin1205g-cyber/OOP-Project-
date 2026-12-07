/**
 * INTERFACE: RescueTeamApplicationRepository
 * PURPOSE: Defines pending team proposal queries and locked review lookup.
 * OOP CONCEPTS: Abstraction keeps persistence details behind a Spring Data interface.
 * INTERACTION: RescueTeamApplicationService uses it during listing, duplicate checks and approval.
 * WHY IT EXISTS: Team creation must be based on one reviewed proposal at a time.
 * বাংলা: Rescue Team আবেদন এবং concurrency-safe review-এর repository।
 */
package com.emergency.management.application.repository;

import com.emergency.management.application.domain.ApplicationStatus;
import com.emergency.management.application.domain.RescueTeamApplication;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RescueTeamApplicationRepository extends JpaRepository<RescueTeamApplication, Long> {
    List<RescueTeamApplication> findAllByStatusOrderBySubmittedAtAsc(ApplicationStatus status);
    boolean existsByProposedTeamNameIgnoreCaseAndStatus(String name, ApplicationStatus status);
    boolean existsByUsernameIgnoreCaseAndStatus(String username, ApplicationStatus status);
    boolean existsByEmailIgnoreCaseAndStatus(String email, ApplicationStatus status);
    boolean existsByMobileNumberAndStatus(String mobileNumber, ApplicationStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select application from RescueTeamApplication application where application.id = :id")
    Optional<RescueTeamApplication> findByIdForUpdate(@Param("id") Long id);
}
