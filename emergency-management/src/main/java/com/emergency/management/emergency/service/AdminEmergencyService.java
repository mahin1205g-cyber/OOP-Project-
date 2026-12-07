/**
 * CLASS: AdminEmergencyService
 * PURPOSE: Implements the admin queue, review, priority and detail workflow.
 * OOP CONCEPTS: Encapsulation centralizes review policy; response records compose safe domain/history projections;
 * constructor-based dependency injection supplies repositories, authenticated identity, notifications and the mapper.
 * INTERACTION: AdminEmergencyController delegates here; assignment operations remain in EmergencyAssignmentService.
 * WHY IT EXISTS: Only authenticated admins may review citizen reports or change their priority.
 * বাংলা: admin queue, review, priority এবং audit detail নিয়ন্ত্রণ করে।
 */
package com.emergency.management.emergency.service;

import com.emergency.management.assignment.domain.AssignmentHistory;
import com.emergency.management.assignment.dto.AssignmentHistoryResponse;
import com.emergency.management.assignment.repository.AssignmentHistoryRepository;
import com.emergency.management.emergency.domain.EmergencyCase;
import com.emergency.management.emergency.domain.EmergencyPriority;
import com.emergency.management.emergency.domain.EmergencyStatus;
import com.emergency.management.emergency.domain.EmergencyStatusHistory;
import com.emergency.management.emergency.dto.AdminEmergencyDetailsResponse;
import com.emergency.management.emergency.dto.AdminEmergencyQueueItem;
import com.emergency.management.emergency.dto.EmergencyProgressUpdateResponse;
import com.emergency.management.emergency.dto.EmergencyResponse;
import com.emergency.management.emergency.dto.EmergencyStatusHistoryResponse;
import com.emergency.management.emergency.dto.PriorityUpdateRequest;
import com.emergency.management.emergency.dto.RejectionRequest;
import com.emergency.management.emergency.repository.EmergencyProgressUpdateRepository;
import com.emergency.management.emergency.repository.EmergencyRepository;
import com.emergency.management.emergency.repository.EmergencyStatusHistoryRepository;
import com.emergency.management.notification.domain.NotificationType;
import com.emergency.management.notification.service.NotificationService;
import com.emergency.management.security.AuthenticatedUserService;
import com.emergency.management.shared.exception.BusinessRuleException;
import com.emergency.management.user.AppUser;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminEmergencyService {
    private final EmergencyRepository emergencyRepository;
    private final EmergencyStatusHistoryRepository statusHistoryRepository;
    private final EmergencyProgressUpdateRepository progressRepository;
    private final AssignmentHistoryRepository assignmentHistoryRepository;
    private final EmergencyReportService reportService;
    private final AuthenticatedUserService authenticatedUserService;
    private final NotificationService notificationService;

    public AdminEmergencyService(EmergencyRepository emergencyRepository,
                                 EmergencyStatusHistoryRepository statusHistoryRepository,
                                 EmergencyProgressUpdateRepository progressRepository,
                                 AssignmentHistoryRepository assignmentHistoryRepository,
                                 EmergencyReportService reportService,
                                 AuthenticatedUserService authenticatedUserService,
                                 NotificationService notificationService) {
        this.emergencyRepository = emergencyRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.progressRepository = progressRepository;
        this.assignmentHistoryRepository = assignmentHistoryRepository;
        this.reportService = reportService;
        this.authenticatedUserService = authenticatedUserService;
        this.notificationService = notificationService;
    }

    /** Filters the live queue in memory after the admin-scoped database read. */
    // Admin projections deliberately include citizen contacts; no citizen-facing endpoint reuses this response.
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<AdminEmergencyQueueItem> listAll(String statusFilter, String query) {
        EmergencyStatus selected = parseFilter(statusFilter);
        String term = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return emergencyRepository.findAllByOrderBySubmittedAtDesc().stream()
                .filter(item -> selected == null || item.getStatus() == selected)
                .filter(item -> term.isBlank() || matches(item, term))
                .map(this::toQueueItem).toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public AdminEmergencyDetailsResponse details(Long emergencyId) {
        EmergencyCase emergency = find(emergencyId);
        List<EmergencyStatusHistoryResponse> status = statusHistoryRepository
                .findAllByEmergencyOrderByChangedAtAsc(emergency).stream().map(this::toStatusResponse).toList();
        List<EmergencyProgressUpdateResponse> progress = progressRepository
                .findAllByEmergencyOrderByUpdatedAtAsc(emergency).stream().map(reportService::toProgressResponse).toList();
        List<AssignmentHistoryResponse> assignments = assignmentHistoryRepository
                .findAllByEmergencyOrderByPerformedAtDesc(emergency).stream().map(this::toAssignmentResponse).toList();
        return new AdminEmergencyDetailsResponse(toQueueItem(emergency), status, progress, assignments);
    }

    // The locked aggregate and its audit/notification records remain in one database transaction.
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public EmergencyResponse approve(Long emergencyId) {
        EmergencyCase report = findForUpdate(emergencyId);
        EmergencyStatus previous = report.getStatus();
        AppUser admin = authenticatedUserService.requireCurrentUser();
        try { report.approve(); }
        catch (IllegalStateException exception) { throw notReviewable(); }
        statusHistoryRepository.save(new EmergencyStatusHistory(report, previous, report.getStatus(), admin,
                "Report approved by admin."));
        notificationService.notifyUser(report.getCitizen(), NotificationType.EMERGENCY_APPROVED,
                "Emergency approved", "Your emergency report has been approved.", report.getId());
        return reportService.toResponse(report);
    }

    // Persist the required reason with the transition before notifying the citizen.
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public EmergencyResponse reject(Long emergencyId, RejectionRequest request) {
        EmergencyCase report = findForUpdate(emergencyId);
        EmergencyStatus previous = report.getStatus();
        AppUser admin = authenticatedUserService.requireCurrentUser();
        try { report.reject(request.reason()); }
        catch (IllegalStateException exception) { throw notReviewable(); }
        statusHistoryRepository.save(new EmergencyStatusHistory(report, previous, report.getStatus(), admin,
                request.reason().trim()));
        notificationService.notifyUser(report.getCitizen(), NotificationType.EMERGENCY_REJECTED,
                "Emergency report update", "Your emergency report was rejected. Review the report details for the reason.", report.getId());
        return reportService.toResponse(report);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public EmergencyResponse updatePriority(Long emergencyId, PriorityUpdateRequest request) {
        EmergencyCase report = findForUpdate(emergencyId);
        try { report.changePriority(request.priority()); }
        catch (IllegalStateException exception) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "PRIORITY_NOT_CHANGEABLE",
                    "Priority cannot change after this emergency is closed.");
        }
        return reportService.toResponse(report);
    }

    public AdminEmergencyQueueItem toQueueItem(EmergencyCase item) {
        AppUser citizen = item.getCitizen();
        return new AdminEmergencyQueueItem(reportService.toResponse(item), citizen.getUsername(), citizen.getFullName(),
                citizen.getEmail(), citizen.getMobileNumber());
    }

    private boolean matches(EmergencyCase item, String term) {
        AppUser citizen = item.getCitizen();
        return contains(item.getTitle(), term) || contains(item.getLocation(), term)
                || contains(item.getDescription(), term) || contains(citizen.getUsername(), term)
                || contains(citizen.getFullName(), term) || contains(citizen.getEmail(), term)
                || contains(citizen.getMobileNumber(), term) || String.valueOf(item.getId()).contains(term);
    }

    private boolean contains(String value, String term) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(term);
    }

    private EmergencyStatus parseFilter(String filter) {
        if (filter == null || filter.isBlank() || "ALL".equalsIgnoreCase(filter)) return null;
        try { return EmergencyStatus.valueOf(filter.toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException exception) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "INVALID_STATUS_FILTER",
                    "The requested emergency status filter is not valid.");
        }
    }

    private EmergencyStatusHistoryResponse toStatusResponse(EmergencyStatusHistory item) {
        return new EmergencyStatusHistoryResponse(item.getId(), item.getPreviousStatus(), item.getStatus(),
                item.getChangedBy().getUsername(), item.getNote(), item.getChangedAt());
    }

    private AssignmentHistoryResponse toAssignmentResponse(AssignmentHistory item) {
        return new AssignmentHistoryResponse(item.getId(), item.getAction(), item.getTeam().getName(),
                item.getTeam().getDistrict(), item.getPreviousTeam() == null ? null : item.getPreviousTeam().getName(),
                item.getPreviousTeam() == null ? null : item.getPreviousTeam().getDistrict(),
                item.getPerformedBy().getUsername(), item.getPerformedAt());
    }

    private BusinessRuleException notReviewable() {
        return new BusinessRuleException(HttpStatus.CONFLICT, "EMERGENCY_NOT_REVIEWABLE",
                "This emergency cannot be reviewed in its current status.");
    }

    private EmergencyCase find(Long id) {
        return emergencyRepository.findById(id).orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND,
                "EMERGENCY_NOT_FOUND", "Emergency report was not found."));
    }

    private EmergencyCase findForUpdate(Long id) {
        return emergencyRepository.findByIdForUpdate(id).orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND,
                "EMERGENCY_NOT_FOUND", "Emergency report was not found."));
    }
}
