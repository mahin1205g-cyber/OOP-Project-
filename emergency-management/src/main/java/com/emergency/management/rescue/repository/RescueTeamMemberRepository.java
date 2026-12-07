/**
 * INTERFACE: RescueTeamMemberRepository
 * PURPOSE: Defines membership persistence and active-team lookup for rescue accounts.
 * OOP CONCEPTS: Abstraction lets services depend on a Spring Data repository contract rather than SQL code.
 * INTERACTION: RescueTeamManagementService administers members; RescueProgressService derives the current team;
 * EmergencyAssignmentService loads the authorized team recipients.
 * WHY IT EXISTS: Team membership is persisted independently from the legacy leader account field.
 * বাংলা: team membership ও authenticated member-এর active team খোঁজার repository contract।
 */
package com.emergency.management.rescue.repository;

import com.emergency.management.rescue.domain.RescueTeam;
import com.emergency.management.rescue.domain.RescueTeamMember;
import com.emergency.management.user.AppUser;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RescueTeamMemberRepository extends JpaRepository<RescueTeamMember, Long> {
    List<RescueTeamMember> findAllByTeamOrderByIdAsc(RescueTeam team);
    List<RescueTeamMember> findAllByTeamAndActiveTrueOrderByIdAsc(RescueTeam team);
    Optional<RescueTeamMember> findByMemberAndActiveTrue(AppUser member);
    Optional<RescueTeamMember> findByTeamAndMember(RescueTeam team, AppUser member);
    Optional<RescueTeamMember> findByIdAndTeam(Long id, RescueTeam team);
    long countByTeam(RescueTeam team);
    long countByTeamAndActiveTrue(RescueTeam team);
    long countByActiveTrue();
    @Query("select case when count(member) > 0 then true else false end "
            + "from RescueTeamMember member where member.member = :account "
            + "and member.active = true and member.team.id <> :teamId")
    boolean hasActiveMembershipOnOtherTeam(@Param("account") AppUser account, @Param("teamId") Long teamId);
}
