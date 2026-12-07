/**
 * CLASS: TeamLeaderService
 * PURPOSE: Shows a leader their own team, adds eligible existing users, and removes members with audit entries.
 * OOP CONCEPTS: Encapsulation centralizes team ownership and capacity rules; constructor-based dependency injection supplies identity,
 * user/team repositories, membership history, and the team response mapper; domain methods update membership and readiness.
 * INTERACTION: TeamLeaderController delegates here; UserRepository supplies existing accounts and membership history
 * stores each change.
 * WHY IT EXISTS: A rescue member must not manage another team's private membership.
 * বাংলা: leader-এর নিজের team-এ member যোগ, অপসারণ ও audit history সংরক্ষণ করে।
 */
package com.emergency.management.application.service;

import com.emergency.management.application.domain.MembershipHistoryAction;
import com.emergency.management.application.domain.TeamMembershipHistory;
import com.emergency.management.application.dto.AddExistingTeamMemberRequest;
import com.emergency.management.application.dto.EligibleRescueMemberResponse;
import com.emergency.management.application.repository.TeamMembershipHistoryRepository;
import com.emergency.management.rescue.domain.RescueTeam;
import com.emergency.management.rescue.domain.RescueTeamMember;
import com.emergency.management.rescue.domain.TeamLifecycleStatus;
import com.emergency.management.rescue.dto.RescueTeamManagementResponse;
import com.emergency.management.rescue.repository.RescueTeamMemberRepository;
import com.emergency.management.rescue.repository.RescueTeamRepository;
import com.emergency.management.rescue.service.RescueTeamManagementService;
import com.emergency.management.security.AuthenticatedUserService;
import com.emergency.management.shared.exception.BusinessRuleException;
import com.emergency.management.user.AppUser;
import com.emergency.management.user.Role;
import com.emergency.management.user.UserRepository;
import java.util.List;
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
    private final UserRepository userRepository;

    public TeamLeaderService(TeamJoinApplicationService joinApplicationService,
            RescueTeamManagementService teamManagementService, RescueTeamMemberRepository memberRepository,
            RescueTeamRepository teamRepository, TeamMembershipHistoryRepository historyRepository,
            AuthenticatedUserService authenticatedUserService, UserRepository userRepository) {
        this.joinApplicationService = joinApplicationService;
        this.teamManagementService = teamManagementService;
        this.memberRepository = memberRepository;
        this.teamRepository = teamRepository;
        this.historyRepository = historyRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('RESCUE_TEAM')")
    public RescueTeamManagementResponse overview() {
        return teamManagementService.toManagementResponse(joinApplicationService.requireLeaderTeam());
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('RESCUE_TEAM')")
    public List<EligibleRescueMemberResponse> eligibleMembers() {
        RescueTeam team = joinApplicationService.requireLeaderTeam();
        if (team.getTeamStatus() == TeamLifecycleStatus.INACTIVE
                || memberRepository.countByTeamAndActiveTrue(team) >= 30) return List.of();
        return userRepository.findAllByRoleAndEnabledTrue(Role.RESCUE_TEAM).stream()
                .filter(account -> memberRepository.findByMemberAndActiveTrue(account).isEmpty())
                .map(account -> new EligibleRescueMemberResponse(account.getId(), account.getUsername(),
                        account.getFullName(), account.getEmail(), account.getMobileNumber()))
                .toList();
    }

    @Transactional
    @PreAuthorize("hasRole('RESCUE_TEAM')")
    public RescueTeamManagementResponse addMember(AddExistingTeamMemberRequest request) {
        AppUser leader = authenticatedUserService.requireCurrentUser();
        RescueTeam ownTeam = joinApplicationService.requireLeaderTeam();
        RescueTeam team = teamRepository.findByIdForUpdate(ownTeam.getId())
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "RESCUE_TEAM_NOT_FOUND",
                        "Rescue team was not found."));
        if (team.getTeamStatus() == TeamLifecycleStatus.INACTIVE) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_NOT_ACCEPTING_MEMBERS",
                    "This rescue team is inactive.");
        }
        if (memberRepository.countByTeamAndActiveTrue(team) >= 30) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_MEMBER_CAPACITY_REACHED",
                    "The team already has thirty active members.");
        }

        AppUser account = userRepository.findByIdAndRole(request.userId(), Role.RESCUE_TEAM)
                .filter(AppUser::isEnabled)
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "RESCUE_MEMBER_NOT_ELIGIBLE",
                        "The selected account is not an enabled rescue-team member."));
        if (memberRepository.findByMemberAndActiveTrue(account).isPresent()) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "MEMBER_ALREADY_ON_ACTIVE_TEAM",
                    "This rescue account already belongs to an active team.");
        }
        RescueTeamMember member = memberRepository.findByTeamAndMember(team, account)
                .orElseGet(() -> new RescueTeamMember(team, account));
        if (member.isActive()) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "MEMBER_ALREADY_ON_ACTIVE_TEAM",
                    "This account is already active on your team.");
        }
        member.activate();
        memberRepository.saveAndFlush(member);
        team.addMember(member);
        // Existing inactive membership rows are already in the aggregate collection, so addMember may return early.
        team.refreshMembershipStatus();
        teamRepository.save(team);
        historyRepository.save(new TeamMembershipHistory(team, member, leader, MembershipHistoryAction.JOINED,
                "Existing rescue account added by the appointed team leader."));
        return teamManagementService.toManagementResponse(team);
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
        if (team.isActive() && memberRepository.countByTeamAndActiveTrue(team) <= 5) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_REQUIRES_FIVE_MEMBERS",
                    "A team must retain at least five active members.");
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
