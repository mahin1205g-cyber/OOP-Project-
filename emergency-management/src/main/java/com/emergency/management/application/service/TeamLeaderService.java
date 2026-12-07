/**
 * CLASS: TeamLeaderService
 * PURPOSE: Shows a leader their own team and removes non-leader members with an audit entry.
 * OOP CONCEPTS: Encapsulation centralizes ownership checks; constructor injection composes the security identity,
 * repositories and team response mapper; domain methods update ArrayList membership and team readiness.
 * INTERACTION: TeamLeaderController delegates to it; only TeamJoinApplicationService grants new memberships.
 * WHY IT EXISTS: A rescue member must not manage another team's private membership.
 * বাংলা: leader-কে নিজের team দেখায় এবং নিরাপদভাবে সদস্য অপসারণ করে।
 */
package com.emergency.management.application.service;

import com.emergency.management.application.domain.MembershipHistoryAction;
import com.emergency.management.application.domain.TeamMembershipHistory;
import com.emergency.management.application.repository.TeamMembershipHistoryRepository;
import com.emergency.management.rescue.domain.RescueTeam;
import com.emergency.management.rescue.domain.RescueTeamMember;
import com.emergency.management.rescue.dto.RescueTeamManagementResponse;
import com.emergency.management.rescue.repository.RescueTeamMemberRepository;
import com.emergency.management.rescue.repository.RescueTeamRepository;
import com.emergency.management.rescue.service.RescueTeamManagementService;
import com.emergency.management.security.AuthenticatedUserService;
import com.emergency.management.shared.exception.BusinessRuleException;
import com.emergency.management.user.AppUser;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TeamLeaderService {
    private final TeamJoinApplicationService joinApplicationService;
    private final RescueTeamManagementService teamManagementService;
    private final RescueTeamMemberRepository memberRepository;
    private final RescueTeamRepository teamRepository;
    private final TeamMembershipHistoryRepository historyRepository;
    private final AuthenticatedUserService authenticatedUserService;

    public TeamLeaderService(TeamJoinApplicationService joinApplicationService,
            RescueTeamManagementService teamManagementService, RescueTeamMemberRepository memberRepository,
            RescueTeamRepository teamRepository, TeamMembershipHistoryRepository historyRepository,
            AuthenticatedUserService authenticatedUserService) {
        this.joinApplicationService = joinApplicationService;
        this.teamManagementService = teamManagementService;
        this.memberRepository = memberRepository;
        this.teamRepository = teamRepository;
        this.historyRepository = historyRepository;
        this.authenticatedUserService = authenticatedUserService;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('RESCUE_TEAM')")
    public RescueTeamManagementResponse overview() {
        return teamManagementService.toManagementResponse(joinApplicationService.requireLeaderTeam());
    }

    @Transactional
    @PreAuthorize("hasRole('RESCUE_TEAM')")
    public RescueTeamManagementResponse removeMember(Long memberId) {
        AppUser leader = authenticatedUserService.requireCurrentUser();
        RescueTeam team = joinApplicationService.requireLeaderTeam();
        team = teamRepository.findByIdForUpdate(team.getId())
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "RESCUE_TEAM_NOT_FOUND", "Rescue team was not found."));
        RescueTeamMember member = memberRepository.findByIdAndTeam(memberId, team)
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "TEAM_MEMBER_NOT_FOUND", "Team member was not found."));
        if (!member.isActive()) throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_MEMBER_INACTIVE", "This member is already inactive.");
        if (member.getId().equals(team.getLeaderMemberId())) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_LEADER_CANNOT_BE_REMOVED", "The appointed team leader cannot remove their own membership.");
        }
        member.deactivate();
        team.removeMember(member);
        team.refreshMembershipStatus();
        teamRepository.save(team);
        historyRepository.save(new TeamMembershipHistory(team, member, leader, MembershipHistoryAction.REMOVED,
                "Member removed by the appointed team leader."));
        return teamManagementService.toManagementResponse(team);
    }
}
