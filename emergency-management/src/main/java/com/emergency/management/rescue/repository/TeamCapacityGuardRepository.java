/**
 * INTERFACE: TeamCapacityGuardRepository
 * PURPOSE: Provides a pessimistic row lock for serialized team/member capacity operations.
 * OOP CONCEPTS: Abstraction hides JPA locking details behind a repository contract.
 * INTERACTION: RescueTeamManagementService obtains the singleton row before counting or changing capacity.
 * WHY IT EXISTS: An empty table cannot be protected by locking existing rescue-team rows during the first insert.
 * বাংলা: team/member capacity change-এর আগে singleton lock row-টি lock করে।
 */
package com.emergency.management.rescue.repository;

import com.emergency.management.rescue.domain.TeamCapacityGuard;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TeamCapacityGuardRepository extends JpaRepository<TeamCapacityGuard, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select guard from TeamCapacityGuard guard where guard.id = :id")
    Optional<TeamCapacityGuard> findByIdForUpdate(@Param("id") Integer id);
}
