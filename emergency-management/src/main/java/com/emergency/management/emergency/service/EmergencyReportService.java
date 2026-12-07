/**
 * CLASS: EmergencyReportService
 * PURPOSE: Creates citizen reports and assembles secure, persisted tracking views.
 * OOP CONCEPTS: Encapsulation owns reporting rules; constructor-based dependency injection supplies repositories and
 * service contracts; associations link reports/events to the citizen and composition embeds the structured address.
 * INTERACTION: CitizenEmergencyController delegates here; EmergencyReportWriter commits report, history, and alert.
 * WHY IT EXISTS: Citizens need validated contacts, coordinate-optional submission, and safe idempotent retries.
 * বাংলা: authenticated citizen-এর ঠিকানা, ঐচ্ছিক স্থানাঙ্ক, duplicate retry, history ও notification পরিচালনা করে।
 */
package com.emergency.management.emergency.service;

import com.emergency.management.emergency.domain.AdministrativeAddress;
import com.emergency.management.emergency.domain.EmergencyCase;
import com.emergency.management.emergency.domain.EmergencyProgressUpdate;
import com.emergency.management.emergency.dto.CitizenEmergencyRequest;
import com.emergency.management.emergency.dto.EmergencyProgressUpdateResponse;
import com.emergency.management.emergency.dto.EmergencyResponse;
import com.emergency.management.emergency.dto.EmergencyStatusHistoryResponse;
import com.emergency.management.emergency.dto.EmergencyTrackingResponse;
import com.emergency.management.emergency.repository.EmergencyProgressUpdateRepository;
import com.emergency.management.emergency.repository.EmergencyRepository;
import com.emergency.management.emergency.repository.EmergencyStatusHistoryRepository;
import com.emergency.management.location.service.BangladeshBoundaryService;
import com.emergency.management.location.dto.AdministrativeAddressDetails;
import com.emergency.management.security.AuthenticatedUserService;
import com.emergency.management.shared.exception.BusinessRuleException;
import com.emergency.management.user.AppUser;
import java.sql.SQLException;
import java.util.List;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmergencyReportService {
    private static final Logger LOGGER = LoggerFactory.getLogger(EmergencyReportService.class);

    private final EmergencyRepository emergencyRepository;
    private final EmergencyStatusHistoryRepository statusHistoryRepository;
    private final EmergencyProgressUpdateRepository progressRepository;
    private final EmergencyReportWriter reportWriter;
    private final AuthenticatedUserService authenticatedUserService;
    private final BangladeshBoundaryService boundaryService;

    public EmergencyReportService(EmergencyRepository emergencyRepository,
                                  EmergencyStatusHistoryRepository statusHistoryRepository,
                                  EmergencyProgressUpdateRepository progressRepository,
                                  EmergencyReportWriter reportWriter,
                                  AuthenticatedUserService authenticatedUserService,
                                  BangladeshBoundaryService boundaryService) {
        this.emergencyRepository = emergencyRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.progressRepository = progressRepository;
        this.reportWriter = reportWriter;
        this.authenticatedUserService = authenticatedUserService;
        this.boundaryService = boundaryService;
    }

    /** Validates the report and delegates the atomic write; duplicate retry races return the winning report. */
    @Transactional
    @PreAuthorize("hasRole('CITIZEN')")
    public EmergencyResponse submit(CitizenEmergencyRequest request) {
        AppUser citizen = authenticatedUserService.requireCurrentUser();
        EmergencyCase existing = emergencyRepository.findBySubmissionKey(request.submissionKey()).orElse(null);
        if (existing != null) {
            if (!existing.getCitizen().getId().equals(citizen.getId())) {
                throw new BusinessRuleException(HttpStatus.CONFLICT, "SUBMISSION_KEY_CONFLICT",
                        "This submission key is already in use. Refresh the form and submit again.");
            }
            return toResponse(existing);
        }
        if ((request.latitude() == null) != (request.longitude() == null)) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "INCOMPLETE_COORDINATES",
                    "Provide both coordinates or leave both empty.");
        }
        if (request.latitude() != null && !boundaryService.contains(request.latitude(), request.longitude())) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "LOCATION_OUTSIDE_BANGLADESH",
                    "Select a point inside Bangladesh.");
        }
        AdministrativeAddress address = request.administrativeAddress() == null
                ? null : request.administrativeAddress().toDomain();
        CreateEmergencyReportCommand command = new CreateEmergencyReportCommand(
                request.title().trim(), request.description().trim(), request.category(), request.location().trim(),
                request.latitude(), request.longitude(), normalizeContactNumber(request.contactNumber()),
                address, request.submissionKey(), citizen.getId());
        try {
            return toResponse(reportWriter.create(command));
        } catch (DataIntegrityViolationException exception) {
            String constraint = logPersistenceConflict(exception);
            // The independently committed insert lets a concurrent retry be recovered after its unique-key race.
            EmergencyCase winningReport = emergencyRepository.findBySubmissionKey(request.submissionKey()).orElse(null);
            if (winningReport != null) {
                if (winningReport.getCitizen().getId().equals(citizen.getId())) return toResponse(winningReport);
                throw new BusinessRuleException(HttpStatus.CONFLICT, "SUBMISSION_KEY_CONFLICT",
                        "This submission key belongs to another account. Refresh the form and submit again.");
            }
            if ("emergencies_status_check".equals(constraint)) {
                throw new BusinessRuleException(HttpStatus.SERVICE_UNAVAILABLE, "EMERGENCY_STATUS_SCHEMA_OUT_OF_SYNC",
                        "Emergency reporting is temporarily unavailable because the database needs an update. "
                                + "Please contact an administrator.");
            }
            throw new BusinessRuleException(HttpStatus.CONFLICT, "REPORT_SAVE_CONFLICT",
                    "The report could not be saved. Please check the report details and try again.");
        }
    }

    /** Logs database diagnostic metadata only; submitted report values and SQL bind parameters stay private. */
    private String logPersistenceConflict(DataIntegrityViolationException exception) {
        String sqlState = null;
        String constraint = null;
        String causeType = exception.getClass().getSimpleName();
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof SQLException sqlException) {
                sqlState = sqlException.getSQLState();
                causeType = sqlException.getClass().getSimpleName();
            }
            if (cause instanceof ConstraintViolationException violation) {
                constraint = violation.getConstraintName();
            }
            cause = cause.getCause();
        }
        LOGGER.warn("Emergency report database constraint rejected a write: sqlState={}, constraint={}, causeType={}",
                sqlState, constraint, causeType);
        return constraint;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CITIZEN')")
    public List<EmergencyResponse> listOwnReports() {
        AppUser citizen = authenticatedUserService.requireCurrentUser();
        return emergencyRepository.findAllByCitizenOrderBySubmittedAtDesc(citizen)
                .stream().map(this::toResponse).toList();
    }

    /** Reads only a report owned by the authenticated citizen and attaches real database history. */
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CITIZEN')")
    public EmergencyTrackingResponse getOwnTracking(Long emergencyId) {
        AppUser citizen = authenticatedUserService.requireCurrentUser();
        EmergencyCase emergency = emergencyRepository.findById(emergencyId)
                .filter(item -> item.getCitizen().getId().equals(citizen.getId()))
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "EMERGENCY_NOT_FOUND",
                        "Emergency report was not found."));
        return trackingFor(emergency);
    }

    public EmergencyTrackingResponse trackingFor(EmergencyCase emergency) {
        List<EmergencyStatusHistoryResponse> statusHistory = statusHistoryRepository
                .findAllByEmergencyOrderByChangedAtAsc(emergency).stream()
                .map(item -> new EmergencyStatusHistoryResponse(item.getId(), item.getPreviousStatus(), item.getStatus(),
                        item.getChangedBy().getUsername(), item.getNote(), item.getChangedAt())).toList();
        List<EmergencyProgressUpdateResponse> progress = progressRepository
                .findAllByEmergencyOrderByUpdatedAtAsc(emergency).stream()
                .map(this::toProgressResponse).toList();
        return new EmergencyTrackingResponse(toResponse(emergency), statusHistory, progress);
    }

    public EmergencyProgressUpdateResponse toProgressResponse(EmergencyProgressUpdate item) {
        return new EmergencyProgressUpdateResponse(item.getId(), item.getStatus(), item.getNote(),
                item.getUpdatedBy().getUsername(), item.getUpdatedAt());
    }

    public EmergencyResponse toResponse(EmergencyCase report) {
        String teamName = report.getAssignedTeam() == null ? null : report.getAssignedTeam().getName();
        return new EmergencyResponse(report.getId(), report.getTitle(), report.getDescription(),
                report.getCategory(), report.getStatus(), report.getPriority(), report.getLocation(),
                report.getContactNumber(), report.getLatitude(), report.getLongitude(),
                report.getRejectionReason(), report.getSubmittedAt(), teamName,
                AdministrativeAddressDetails.from(report.getAdministrativeAddress()));
    }

    private String normalizeContactNumber(String value) {
        String compact = value.replaceAll("[\\s-]", "");
        if (compact.startsWith("+880")) return compact;
        if (compact.startsWith("880")) return "+" + compact;
        return "+88" + compact;
    }
}
