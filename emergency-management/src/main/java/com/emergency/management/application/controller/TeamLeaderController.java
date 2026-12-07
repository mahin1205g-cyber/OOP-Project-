/**
 * CLASS: TeamLeaderController
 * PURPOSE: Exposes a rescue leader’s own team, existing-member linking/removal, and join-request review actions.
 * OOP CONCEPTS: Encapsulation keeps the HTTP boundary small; constructor-based dependency injection supplies team-leader services;
 * method security restricts requests to RESCUE_TEAM and the service verifies appointed leadership.
 * INTERACTION: TeamLeaderService and TeamJoinApplicationService derive team ownership from SecurityContext.
 * WHY IT EXISTS: A leader must never manage membership in a different team.
 * বাংলা: appointed team leader-এর own team-এ existing member add/remove ও membership review API প্রকাশ করে।
 */
package com.emergency.management.application.controller;

import com.emergency.management.application.dto.ApplicationDecisionRequest;
import com.emergency.management.application.dto.AddExistingTeamMemberRequest;
import com.emergency.management.application.dto.EligibleRescueMemberResponse;
import com.emergency.management.application.dto.TeamJoinApplicationResponse;
import com.emergency.management.application.dto.TeamMembershipHistoryResponse;
import com.emergency.management.application.service.TeamJoinApplicationService;
import com.emergency.management.application.service.TeamLeaderService;
import com.emergency.management.application.service.TeamMembershipHistoryService;
import com.emergency.management.rescue.dto.RescueTeamManagementResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rescue-team/team")
@PreAuthorize("hasRole('RESCUE_TEAM')")
public class TeamLeaderController {
    private final TeamLeaderService teamLeaderService;
    private final TeamJoinApplicationService joinApplicationService;
    private final TeamMembershipHistoryService membershipHistoryService;

    public TeamLeaderController(TeamLeaderService teamLeaderService, TeamJoinApplicationService joinApplicationService,
            TeamMembershipHistoryService membershipHistoryService) {
        this.teamLeaderService = teamLeaderService;
        this.joinApplicationService = joinApplicationService;
        this.membershipHistoryService = membershipHistoryService;
    }

    @GetMapping
    public RescueTeamManagementResponse overview() { return teamLeaderService.overview(); }

    @PostMapping("/members")
    public RescueTeamManagementResponse addMember(@Valid @RequestBody AddExistingTeamMemberRequest request) {
        return teamLeaderService.addMember(request);
    }

    @GetMapping("/eligible-members")
    public List<EligibleRescueMemberResponse> eligibleMembers() { return teamLeaderService.eligibleMembers(); }

    @GetMapping("/membership-history")
    public List<TeamMembershipHistoryResponse> membershipHistory() { return membershipHistoryService.forCurrentLeader(); }

    @GetMapping("/join-applications")
    public List<TeamJoinApplicationResponse> pendingApplications() { return joinApplicationService.pendingForCurrentLeader(); }

    @PostMapping("/join-applications/{id}/approve")
    public TeamJoinApplicationResponse approve(@PathVariable Long id) { return joinApplicationService.approve(id); }

    @PostMapping("/join-applications/{id}/reject")
    public TeamJoinApplicationResponse reject(@PathVariable Long id,
            @Valid @RequestBody ApplicationDecisionRequest request) { return joinApplicationService.reject(id, request); }

    @DeleteMapping("/members/{memberId}")
    public RescueTeamManagementResponse removeMember(@PathVariable Long memberId) {
        return teamLeaderService.removeMember(memberId);
    }
}
