/**
 * CLASS: AdminRescueTeamController
 * PURPOSE: Exposes the ADMIN-only rescue-team capacity, creation, member management, and lifecycle API.
 * OOP CONCEPTS: Encapsulation keeps routing at the HTTP boundary; constructor-based dependency injection supplies a service;
 * dependency inversion delegates all business rules to RescueTeamManagementService.
 * INTERACTION: Spring Security and method rules require ADMIN; the service uses authenticated persistence rules.
 * WHY IT EXISTS: Team management must be a real protected backend workflow, not a frontend-only control.
 * বাংলা: team তৈরি, member management ও lifecycle API শুধু ADMIN-এর জন্য প্রকাশ করে।
 */
package com.emergency.management.rescue.controller;

import com.emergency.management.rescue.dto.CreateRescueTeamRequest;
import com.emergency.management.rescue.dto.RegisterRescueTeamMemberRequest;
import com.emergency.management.rescue.dto.RescueTeamCapacityResponse;
import com.emergency.management.rescue.dto.RescueTeamManagementResponse;
import com.emergency.management.rescue.dto.TeamActivationRequest;
import com.emergency.management.rescue.dto.TeamAvailabilityRequest;
import com.emergency.management.rescue.dto.TeamAssignmentHistoryResponse;
import com.emergency.management.rescue.service.RescueTeamManagementService;
import com.emergency.management.application.dto.AppointTeamLeaderRequest;
import com.emergency.management.application.service.AdminTeamLeaderService;
import com.emergency.management.application.dto.TeamMembershipHistoryResponse;
import com.emergency.management.application.service.TeamMembershipHistoryService;
import com.emergency.management.assignment.service.EmergencyAssignmentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/rescue-teams")
@PreAuthorize("hasRole('ADMIN')")
public class AdminRescueTeamController {
    private final RescueTeamManagementService service;
    private final EmergencyAssignmentService assignmentService;
    private final AdminTeamLeaderService leaderService;
    private final TeamMembershipHistoryService membershipHistoryService;

    public AdminRescueTeamController(RescueTeamManagementService service,
                                     EmergencyAssignmentService assignmentService,
                                     AdminTeamLeaderService leaderService,
                                     TeamMembershipHistoryService membershipHistoryService) {
        this.service = service;
        this.assignmentService = assignmentService;
        this.leaderService = leaderService;
        this.membershipHistoryService = membershipHistoryService;
    }

    @GetMapping
    public List<RescueTeamManagementResponse> listTeams() {
        return service.listTeams();
    }

    @GetMapping("/capacity")
    public RescueTeamCapacityResponse capacity() {
        return service.capacity();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RescueTeamManagementResponse createTeam(@Valid @RequestBody CreateRescueTeamRequest request) {
        return service.createTeam(request);
    }

    @PostMapping("/{teamId}/members")
    @ResponseStatus(HttpStatus.CREATED)
    public RescueTeamManagementResponse registerMember(@PathVariable Long teamId,
            @Valid @RequestBody RegisterRescueTeamMemberRequest request) {
        return service.registerMember(teamId, request);
    }

    @DeleteMapping("/{teamId}/members/{memberId}")
    public RescueTeamManagementResponse removeMember(@PathVariable Long teamId, @PathVariable Long memberId) {
        return service.removeMember(teamId, memberId);
    }

    @PatchMapping("/{teamId}/activation")
    public RescueTeamManagementResponse setActivation(@PathVariable Long teamId,
            @Valid @RequestBody TeamActivationRequest request) {
        return service.setActivation(teamId, request);
    }

    @PatchMapping("/{teamId}/leader")
    public RescueTeamManagementResponse appointLeader(@PathVariable Long teamId,
            @Valid @RequestBody AppointTeamLeaderRequest request) {
        return leaderService.appoint(teamId, request);
    }

    @PatchMapping("/{teamId}/availability")
    public RescueTeamManagementResponse setAvailability(@PathVariable Long teamId,
            @Valid @RequestBody TeamAvailabilityRequest request) {
        return service.setAvailability(teamId, request);
    }

    @GetMapping("/{teamId}/assignment-history")
    public List<TeamAssignmentHistoryResponse> teamAssignmentHistory(@PathVariable Long teamId) {
        return assignmentService.teamHistory(teamId);
    }

    @GetMapping("/{teamId}/membership-history")
    public List<TeamMembershipHistoryResponse> teamMembershipHistory(@PathVariable Long teamId) {
        return membershipHistoryService.forAdmin(teamId);
    }
}
