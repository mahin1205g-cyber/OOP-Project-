/**
 * CLASS: RescueProgressService
 * PURPOSE: Lists, accepts and updates only emergencies assigned to the signed-in member's team.
 * OOP CONCEPTS: Encapsulation owns progress policy; constructor-based dependency injection supplies identity,
 * persistence, and notification abstractions; associations link progress records to reports and staff accounts.
 * OOP EXAMPLE: updateProgress() delegates legal status changes to EmergencyCase.updateProgress().
 * INTERACTION: RescueTeamController delegates actions here; EmergencyCase enforces lifecycle transitions.
 * WHY IT EXISTS: Rescue staff must not choose reports, change ownership or update another team's work.
 * বাংলা: authenticated rescue member-এর active team-এর assigned report পরিচালনা করে।
 */
package com.emergency.management.emergency.service;

import com.emergency.management.emergency.domain.EmergencyCase;
import com.emergency.management.emergency.domain.EmergencyProgressUpdate;
import com.emergency.management.emergency.domain.EmergencyStatus;
import com.emergency.management.emergency.domain.EmergencyStatusHistory;
import com.emergency.management.emergency.dto.EmergencyProgressRequest;
import com.emergency.management.emergency.dto.EmergencyResponse;
import com.emergency.management.emergency.repository.EmergencyProgressUpdateRepository;
import com.emergency.management.emergency.repository.EmergencyRepository;
import com.emergency.management.emergency.repository.EmergencyStatusHistoryRepository;
import com.emergency.management.notification.domain.NotificationType;
import com.emergency.management.notification.service.NotificationService;
import com.emergency.management.security.AuthenticatedUserService;
import com.emergency.management.shared.exception.BusinessRuleException;
import com.emergency.management.user.AppUser;
import com.emergency.management.user.Role;
import com.emergency.management.rescue.domain.RescueTeam;
import com.emergency.management.rescue.domain.RescueTeamMember;
import com.emergency.management.rescue.repository.RescueTeamMemberRepository;
import com.emergency.management.rescue.repository.RescueTeamRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RescueProgressService {
    private final EmergencyRepository emergencyRepository;
    private final EmergencyProgressUpdateRepository progressRepository;
    private final EmergencyStatusHistoryRepository statusHistoryRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final EmergencyReportService emergencyReportService;
    private final NotificationService notificationService;
    private final RescueTeamMemberRepository teamMemberRepository;
    private final RescueTeamRepository teamRepository;

    public RescueProgressService(EmergencyRepository emergencyRepository,
                                 EmergencyProgressUpdateRepository progressRepository,
                                 EmergencyStatusHistoryRepository statusHistoryRepository,
                                 AuthenticatedUserService authenticatedUserService,
                                 EmergencyReportService emergencyReportService,
                                 NotificationService notificationService,
                                 RescueTeamMemberRepository teamMemberRepository,
                                 RescueTeamRepository teamRepository) {
        this.emergencyRepository = emergencyRepository;
        this.progressRepository = progressRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.emergencyReportService = emergencyReportService;
        this.notificationService = notificationService;
        this.teamMemberRepository = teamMemberRepository;
        this.teamRepository = teamRepository;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('RESCUE_TEAM')")
    public List<EmergencyResponse> listAssignedEmergencies() {
        AppUser member = authenticatedUserService.requireCurrentUser();
        RescueTeam team = teamMemberRepository.findByMemberAndActiveTrue(member)
                .map(RescueTeamMember::getTeam).orElseGet(member::getRescueTeam);
        if (team == null) return List.of();
        return emergencyRepository.findAllByAssignedTeamOrderBySubmittedAtDesc(team).stream()
                .map(emergencyReportService::toResponse).toList();
    }

    /** Records that the assigned team accepted the work; the client cannot supply team or actor IDs. */
    // Team identity comes from the security context and is checked against the persisted assignment.
    @Transactional
    @PreAuthorize("hasRole('RESCUE_TEAM')")
    public EmergencyResponse accept(Long emergencyId) {
        AppUser staff = authenticatedUserService.requireCurrentUser();
        EmergencyCase emergency = requireOwnAssignment(emergencyId, staff);
        EmergencyStatus previous = emergency.getStatus();
        try { emergency.acceptAssignment(); }
        catch (IllegalStateException exception) { throw invalidTransition(); }
        statusHistoryRepository.save(new EmergencyStatusHistory(emergency, previous, emergency.getStatus(), staff,
                "Rescue team accepted the assignment."));
        notificationService.notifyUser(emergency.getCitizen(), NotificationType.ASSIGNMENT_ACCEPTED,
                "Rescue team accepted", "The assigned rescue team accepted your emergency.", emergency.getId());
        return emergencyReportService.toResponse(emergency);
    }

    /** Stores each note and lifecycle change atomically; a resolved update is the final rescue report. */
    // Notes, status events and citizen notifications are recorded together for each lifecycle change.
    @Transactional
    @PreAuthorize("hasRole('RESCUE_TEAM')")
    public EmergencyResponse update(Long emergencyId, EmergencyProgressRequest request) {
        AppUser staff = authenticatedUserService.requireCurrentUser();
        EmergencyCase emergency = requireOwnAssignment(emergencyId, staff);
        EmergencyStatus previous = emergency.getStatus();
        try { emergency.updateProgress(request.status()); }
        catch (IllegalStateException | IllegalArgumentException exception) { throw invalidTransition(); }
        progressRepository.save(new EmergencyProgressUpdate(emergency, staff, request.status(), request.note().trim()));
        if (previous != emergency.getStatus()) {
            statusHistoryRepository.save(new EmergencyStatusHistory(emergency, previous, emergency.getStatus(), staff,
                    request.note().trim()));
            NotificationType type = request.status() == EmergencyStatus.RESOLVED
                    ? NotificationType.EMERGENCY_RESOLVED : NotificationType.RESCUE_STARTED;
            String title = request.status() == EmergencyStatus.RESOLVED ? "Emergency resolved" : "Rescue operation started";
            String message = request.status() == EmergencyStatus.RESOLVED
                    ? "The rescue team marked your emergency resolved." : "The rescue team started responding to your emergency.";
            notificationService.notifyUser(emergency.getCitizen(), type, title, message, emergency.getId());
            if (request.status() == EmergencyStatus.RESOLVED) {
                notificationService.notifyRole(Role.ADMIN, NotificationType.EMERGENCY_RESOLVED,
                        "Emergency task completed", "The assigned rescue team marked an emergency resolved.",
                        emergency.getId());
                RescueTeam assignedTeam = teamRepository.findByIdForUpdate(emergency.getAssignedTeam().getId())
                        .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "RESCUE_TEAM_NOT_FOUND",
                                "Rescue team was not found."));
                if (assignedTeam.isActive()) {
                    assignedTeam.markAvailable();
                    teamRepository.save(assignedTeam);
                }
            }
        }
        return emergencyReportService.toResponse(emergency);
    }

    private EmergencyCase requireOwnAssignment(Long id, AppUser staff) {
        RescueTeamMember membership = teamMemberRepository.findByMemberAndActiveTrue(staff).orElse(null);
        RescueTeam team = membership == null ? staff.getRescueTeam() : membership.getTeam();
        if (team == null) {
            throw new BusinessRuleException(HttpStatus.FORBIDDEN, "RESCUE_TEAM_NOT_LINKED",
                    "This rescue account is not linked to an active team.");
        }
        EmergencyCase emergency = emergencyRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "EMERGENCY_NOT_FOUND",
                        "Emergency report was not found."));
        if (emergency.getAssignedTeam() == null
                || !emergency.getAssignedTeam().getId().equals(team.getId())) {
            throw new BusinessRuleException(HttpStatus.FORBIDDEN, "EMERGENCY_NOT_ASSIGNED_TO_TEAM",
                    "This emergency is not assigned to your rescue team.");
        }
        return emergency;
    }

    private BusinessRuleException invalidTransition() {
        return new BusinessRuleException(HttpStatus.CONFLICT, "INVALID_EMERGENCY_TRANSITION",
                "This status change is not allowed for the assigned emergency.");
    }
}
