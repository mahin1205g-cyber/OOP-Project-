/**
 * CLASS: AdminTeamLeaderService
 * PURPOSE: Appoints a verified active rescue member as the leader of a selected team.
 * OOP CONCEPTS: Encapsulation owns appointment policy; constructor-based dependency injection supplies locked repositories and
 * authenticated identity; RescueTeam's domain method guards leader association and lifecycle state.
 * INTERACTION: AdminRescueTeamController delegates here; membership history records the actual Admin actor.
 * WHY IT EXISTS: Rescue members cannot appoint themselves or change the owner of another team.
 * বাংলা: authenticated Admin-এর মাধ্যমে যাচাইকৃত team member-কে leader করে এবং history রাখে।
 */
package com.emergency.management.application.service;

import com.emergency.management.application.domain.MembershipHistoryAction;
import com.emergency.management.application.domain.TeamMembershipHistory;
import com.emergency.management.application.dto.AppointTeamLeaderRequest;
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
public class AdminTeamLeaderService {
    private final RescueTeamRepository teamRepository;
    private final RescueTeamMemberRepository memberRepository;
    private final TeamMembershipHistoryRepository historyRepository;
    private final RescueTeamManagementService managementService;
    private final AuthenticatedUserService authenticatedUserService;

    public AdminTeamLeaderService(RescueTeamRepository teamRepository, RescueTeamMemberRepository memberRepository,
            TeamMembershipHistoryRepository historyRepository, RescueTeamManagementService managementService,
            AuthenticatedUserService authenticatedUserService) {
        this.teamRepository = teamRepository;
        this.memberRepository = memberRepository;
        this.historyRepository = historyRepository;
        this.managementService = managementService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public RescueTeamManagementResponse appoint(Long teamId, AppointTeamLeaderRequest request) {
        AppUser admin = authenticatedUserService.requireCurrentUser();
        RescueTeam team = teamRepository.findByIdForUpdate(teamId)
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "RESCUE_TEAM_NOT_FOUND", "Rescue team was not found."));
        RescueTeamMember member = memberRepository.findByIdAndTeam(request.memberId(), team)
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.BAD_REQUEST, "INVALID_TEAM_LEADER",
                        "The selected leader must belong to this team."));
        if (!member.isActive() || !member.getMember().isEnabled()
                || member.getMember().getRole() != com.emergency.management.user.Role.RESCUE_TEAM) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_LEADER_NOT_ELIGIBLE",
                    "The selected leader must be an enabled active RESCUE_TEAM member.");
        }
        team.appointLeader(member);
        teamRepository.save(team);
        historyRepository.save(new TeamMembershipHistory(team, member, admin,
                MembershipHistoryAction.LEADER_APPOINTED, "Leader appointed by an administrator."));
        return managementService.toManagementResponse(team);
    }
}
