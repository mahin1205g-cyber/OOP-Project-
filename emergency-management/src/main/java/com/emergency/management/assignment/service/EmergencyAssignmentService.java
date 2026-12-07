/**
 * CLASS: EmergencyAssignmentService
 * PURPOSE: Performs admin-only assignment changes and delivers alerts to all active team members.
 * OOP CONCEPTS: Encapsulation keeps assignment rules in this service; constructor-based dependency injection supplies
 * repository and notification contracts; associations link each audit event to its report, team, and admin actor.
 * OOP EXAMPLE: assign()/reassign() call EmergencyCase domain methods and persist AssignmentHistory in the transaction.
 * INTERACTION: AdminEmergencyController delegates assignment actions here; actor identity comes from SecurityContext.
 * WHY IT EXISTS: Only an admin may assign an active team with five to thirty members to an approved report.
 * বাংলা: শুধু admin-এর মাধ্যমে যাচাইকৃত team assignment এবং audit history পরিচালনা করে।
 */
package com.emergency.management.assignment.service;

import com.emergency.management.assignment.domain.AssignmentAction;
import com.emergency.management.assignment.domain.AssignmentHistory;
import com.emergency.management.assignment.dto.AssignmentHistoryResponse;
import com.emergency.management.assignment.dto.AssignmentRequest;
import com.emergency.management.assignment.repository.AssignmentHistoryRepository;
import com.emergency.management.emergency.domain.EmergencyCase;
import com.emergency.management.emergency.domain.EmergencyStatus;
import com.emergency.management.emergency.domain.EmergencyStatusHistory;
import com.emergency.management.emergency.dto.EmergencyResponse;
import com.emergency.management.emergency.repository.EmergencyRepository;
import com.emergency.management.emergency.repository.EmergencyStatusHistoryRepository;
import com.emergency.management.emergency.service.EmergencyReportService;
import com.emergency.management.notification.domain.NotificationType;
import com.emergency.management.notification.service.NotificationService;
import com.emergency.management.rescue.domain.RescueTeam;
import com.emergency.management.rescue.domain.RescueTeamMember;
import com.emergency.management.rescue.domain.TeamAvailabilityStatus;
import com.emergency.management.rescue.dto.RescueTeamMemberResponse;
import com.emergency.management.rescue.dto.RescueTeamResponse;
import com.emergency.management.rescue.dto.TeamAssignmentHistoryResponse;
import com.emergency.management.rescue.repository.RescueTeamMemberRepository;
import com.emergency.management.rescue.repository.RescueTeamRepository;
import com.emergency.management.security.AuthenticatedUserService;
import com.emergency.management.shared.exception.BusinessRuleException;
import com.emergency.management.user.AppUser;
import com.emergency.management.user.Role;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class EmergencyAssignmentService {
    private final EmergencyRepository emergencyRepository;
    private final RescueTeamRepository rescueTeamRepository;
    private final RescueTeamMemberRepository teamMemberRepository;
    private final AssignmentHistoryRepository historyRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final EmergencyReportService emergencyReportService;
    private final EmergencyStatusHistoryRepository statusHistoryRepository;
    private final NotificationService notificationService;

    public EmergencyAssignmentService(EmergencyRepository emergencyRepository,
                                      RescueTeamRepository rescueTeamRepository,
                                      RescueTeamMemberRepository teamMemberRepository,
                                      AssignmentHistoryRepository historyRepository,
                                      AuthenticatedUserService authenticatedUserService,
                                      EmergencyReportService emergencyReportService,
                                      EmergencyStatusHistoryRepository statusHistoryRepository,
                                      NotificationService notificationService) {
        this.emergencyRepository = emergencyRepository;
        this.rescueTeamRepository = rescueTeamRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.historyRepository = historyRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.emergencyReportService = emergencyReportService;
        this.statusHistoryRepository = statusHistoryRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<RescueTeamResponse> listEligibleTeams() {
        return rescueTeamRepository.findAllByActiveTrueOrderByDistrictAscNameAsc().stream()
                .filter(this::isEligible)
                .filter(this::hasNoActiveAssignment)
                .map(this::toTeamResponse)
                .toList();
    }

    // Lock both the emergency and selected team so concurrent admins cannot overbook an available team.
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public EmergencyResponse assign(Long emergencyId, AssignmentRequest request) {
        EmergencyCase emergency = findEmergencyForUpdate(emergencyId);
        if (emergency.getStatus() != EmergencyStatus.APPROVED) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "EMERGENCY_NOT_APPROVED",
                    "Only an approved emergency can receive its first team assignment.");
        }
        RescueTeam team = findEligibleTeam(request.teamId());
        AppUser admin = authenticatedUserService.requireCurrentUser();
        emergency.assign(team);
        team.markBusy();
        emergencyRepository.save(emergency);
        rescueTeamRepository.save(team);
        historyRepository.save(new AssignmentHistory(emergency, team, null, admin, AssignmentAction.ASSIGNED));
        statusHistoryRepository.save(new EmergencyStatusHistory(emergency, EmergencyStatus.APPROVED,
                EmergencyStatus.ASSIGNED, admin, "Rescue team assigned by admin."));
        notifyTeam(team, NotificationType.TEAM_ASSIGNED,
                "New emergency assignment", "A new emergency has been assigned to your team.", emergency.getId());
        notificationService.notifyUser(emergency.getCitizen(), NotificationType.TEAM_ASSIGNED,
                "Rescue team assigned", "A rescue team has been assigned to your emergency.", emergency.getId());
        return emergencyReportService.toResponse(emergency);
    }

    // Preserve the assigned lifecycle state while recording the team change and notifying all affected accounts.
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public EmergencyResponse reassign(Long emergencyId, AssignmentRequest request) {
        EmergencyCase emergency = findEmergencyForUpdate(emergencyId);
        if (emergency.getStatus() != EmergencyStatus.ASSIGNED) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "EMERGENCY_NOT_ASSIGNED",
                    "Only an assigned emergency can be reassigned.");
        }
        RescueTeam previousTeam = emergency.getAssignedTeam();
        RescueTeam lockedPreviousTeam = rescueTeamRepository.findByIdForUpdate(previousTeam.getId())
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "RESCUE_TEAM_NOT_FOUND",
                        "Rescue team was not found."));
        if (previousTeam.getId().equals(request.teamId())) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "TEAM_ALREADY_ASSIGNED",
                    "This rescue team is already assigned to the emergency.");
        }
        RescueTeam nextTeam = findEligibleTeam(request.teamId());
        AppUser admin = authenticatedUserService.requireCurrentUser();
        emergency.reassign(nextTeam);
        if (lockedPreviousTeam.isActive()) lockedPreviousTeam.markAvailable();
        nextTeam.markBusy();
        emergencyRepository.save(emergency);
        rescueTeamRepository.save(lockedPreviousTeam);
        rescueTeamRepository.save(nextTeam);
        historyRepository.save(new AssignmentHistory(emergency, nextTeam, lockedPreviousTeam, admin, AssignmentAction.REASSIGNED));
        notifyTeam(lockedPreviousTeam, NotificationType.TEAM_REASSIGNED,
                "Emergency reassigned", "An emergency was reassigned away from your team.", emergency.getId());
        notifyTeam(nextTeam, NotificationType.TEAM_ASSIGNED,
                "New emergency assignment", "A new emergency has been assigned to your team.", emergency.getId());
        notificationService.notifyUser(emergency.getCitizen(), NotificationType.TEAM_REASSIGNED,
                "Rescue team updated", "The rescue team assigned to your emergency has changed.", emergency.getId());
        return emergencyReportService.toResponse(emergency);
    }

    // Cancelling an unaccepted assignment returns the report to APPROVED in the same transaction as its history.
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public EmergencyResponse cancel(Long emergencyId) {
        EmergencyCase emergency = findEmergencyForUpdate(emergencyId);
        if (emergency.getStatus() != EmergencyStatus.ASSIGNED
                || emergency.getAssignedTeam() == null) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "EMERGENCY_NOT_ASSIGNED",
                    "This emergency has no active team assignment to cancel.");
        }
        RescueTeam previousTeam = emergency.getAssignedTeam();
        AppUser admin = authenticatedUserService.requireCurrentUser();
        emergency.cancelAssignment();
        RescueTeam lockedPreviousTeam = rescueTeamRepository.findByIdForUpdate(previousTeam.getId())
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "RESCUE_TEAM_NOT_FOUND",
                        "Rescue team was not found."));
        if (lockedPreviousTeam.isActive()) lockedPreviousTeam.markAvailable();
        emergencyRepository.save(emergency);
        rescueTeamRepository.save(lockedPreviousTeam);
        historyRepository.save(new AssignmentHistory(emergency, previousTeam, null, admin, AssignmentAction.CANCELLED));
        statusHistoryRepository.save(new EmergencyStatusHistory(emergency, EmergencyStatus.ASSIGNED,
                EmergencyStatus.APPROVED, admin, "Rescue team assignment cancelled by admin."));
        notifyTeam(lockedPreviousTeam, NotificationType.TEAM_REASSIGNED,
                "Emergency assignment cancelled", "An emergency assignment was cancelled.", emergency.getId());
        notificationService.notifyUser(emergency.getCitizen(), NotificationType.TEAM_REASSIGNED,
                "Rescue team assignment updated", "The rescue team assignment was cancelled.", emergency.getId());
        return emergencyReportService.toResponse(emergency);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<AssignmentHistoryResponse> history(Long emergencyId) {
        EmergencyCase emergency = emergencyRepository.findById(emergencyId)
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "EMERGENCY_NOT_FOUND",
                        "Emergency report was not found."));
        return historyRepository.findAllByEmergencyOrderByPerformedAtDesc(emergency).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<TeamAssignmentHistoryResponse> teamHistory(Long teamId) {
        RescueTeam team = rescueTeamRepository.findById(teamId)
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "RESCUE_TEAM_NOT_FOUND",
                        "Rescue team was not found."));
        return historyRepository.findAllByTeamParticipationOrderByPerformedAtDesc(team).stream()
                .map(item -> new TeamAssignmentHistoryResponse(item.getId(), item.getEmergency().getId(),
                        item.getAction(), item.getTeam().getName(),
                        item.getPreviousTeam() == null ? null : item.getPreviousTeam().getName(),
                        item.getPerformedBy().getUsername(), item.getPerformedAt()))
                .toList();
    }

    private AssignmentHistoryResponse toResponse(AssignmentHistory item) {
        RescueTeam team = item.getTeam();
        RescueTeam previous = item.getPreviousTeam();
        return new AssignmentHistoryResponse(item.getId(), item.getAction(), team.getName(), team.getDistrict(),
                previous == null ? null : previous.getName(), previous == null ? null : previous.getDistrict(),
                item.getPerformedBy().getUsername(), item.getPerformedAt());
    }

    private EmergencyCase findEmergencyForUpdate(Long id) {
        return emergencyRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "EMERGENCY_NOT_FOUND",
                        "Emergency report was not found."));
    }

    private RescueTeam findEligibleTeam(Long id) {
        RescueTeam team = rescueTeamRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "RESCUE_TEAM_NOT_FOUND",
                        "Rescue team was not found."));
        if (!isEligible(team) || !hasNoActiveAssignment(team)) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "RESCUE_TEAM_INELIGIBLE",
                    "This rescue team is not eligible or is already handling an active emergency.");
        }
        return team;
    }

    private boolean isEligible(RescueTeam team) {
        if (!team.isActive() || !team.isEligible()
                || team.getAvailabilityStatus() != TeamAvailabilityStatus.AVAILABLE
                || team.getAccount() == null || !team.getAccount().isEnabled()
                || team.getAccount().getRole() != Role.RESCUE_TEAM) return false;
        List<RescueTeamMember> members = teamMemberRepository.findAllByTeamAndActiveTrueOrderByIdAsc(team);
        return members.size() >= 5 && members.size() <= 30 && members.stream().allMatch(member -> member.getMember().isEnabled()
                && member.getMember().getRole() == Role.RESCUE_TEAM);
    }

    private boolean hasNoActiveAssignment(RescueTeam team) {
        return emergencyRepository.findAllByAssignedTeamOrderBySubmittedAtDesc(team).stream()
                .noneMatch(emergency -> emergency.getStatus() == EmergencyStatus.ASSIGNED
                        || emergency.getStatus() == EmergencyStatus.ACCEPTED
                        || emergency.getStatus() == EmergencyStatus.IN_PROGRESS);
    }

    private RescueTeamResponse toTeamResponse(RescueTeam team) {
        List<RescueTeamMember> members = teamMemberRepository.findAllByTeamAndActiveTrueOrderByIdAsc(team);
        List<RescueTeamMemberResponse> memberViews = members.stream().map(member -> {
            AppUser user = member.getMember();
            return new RescueTeamMemberResponse(member.getId(), user.getId(), user.getUsername(), user.getFullName(),
                    user.getEmail(), user.getMobileNumber(), member.isActive(),
                    team.getLeaderMemberId() != null && team.getLeaderMemberId().equals(member.getId()));
        }).toList();
        String leaderName = memberViews.stream().filter(RescueTeamMemberResponse::teamLeader)
                .map(RescueTeamMemberResponse::fullName).findFirst().orElse(null);
        long workload = emergencyRepository.countByAssignedTeamAndStatusIn(team,
                List.of(EmergencyStatus.ASSIGNED, EmergencyStatus.ACCEPTED, EmergencyStatus.IN_PROGRESS));
        return new RescueTeamResponse(team.getId(), team.getName(), team.getDistrict(),
                team.getAvailabilityStatus().name(), team.getLeaderMemberId(), leaderName, workload, memberViews);
    }

    private void notifyTeam(RescueTeam team, NotificationType type, String title, String message, Long emergencyId) {
        List<AppUser> recipients = teamMemberRepository.findAllByTeamAndActiveTrueOrderByIdAsc(team).stream()
                .map(RescueTeamMember::getMember)
                .filter(AppUser::isEnabled)
                .toList();
        if (recipients.isEmpty() && team.getAccount() != null && team.getAccount().isEnabled()) {
            recipients = List.of(team.getAccount());
        }
        recipients.forEach(member -> notificationService.notifyUser(member, type, title, message, emergencyId));
    }
}
