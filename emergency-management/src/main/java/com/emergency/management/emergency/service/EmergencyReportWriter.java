/**
 * CLASS: EmergencyReportWriter
 * PURPOSE: Persists a report together with its initial status history and administrator notification.
 * OOP CONCEPTS: Encapsulation groups one atomic write operation; constructor-based dependency injection supplies
 * repository and notification interfaces; transaction coordination saves the report, audit row, and alert together.
 * INTERACTION: EmergencyReportService calls this separate Spring bean so a failed insert can be recovered outside
 * the writer transaction when two requests reuse the same idempotency key.
 * WHY IT EXISTS: Independent transaction boundaries make retry recovery reliable without losing audit records.
 * বাংলা: প্রতিবেদন, প্রথম history এবং admin notification এক transaction-এ সংরক্ষণ করে।
 */
package com.emergency.management.emergency.service;

import com.emergency.management.emergency.domain.EmergencyCase;
import com.emergency.management.emergency.domain.EmergencyStatus;
import com.emergency.management.emergency.domain.EmergencyStatusHistory;
import com.emergency.management.emergency.repository.EmergencyRepository;
import com.emergency.management.emergency.repository.EmergencyStatusHistoryRepository;
import com.emergency.management.notification.domain.NotificationType;
import com.emergency.management.notification.service.NotificationService;
import com.emergency.management.user.AppUser;
import com.emergency.management.user.UserRepository;
import com.emergency.management.shared.exception.BusinessRuleException;
import org.springframework.http.HttpStatus;
import com.emergency.management.user.Role;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmergencyReportWriter {
    private final EmergencyRepository emergencyRepository;
    private final EmergencyStatusHistoryRepository statusHistoryRepository;
    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public EmergencyReportWriter(EmergencyRepository emergencyRepository,
                                 EmergencyStatusHistoryRepository statusHistoryRepository,
                                 NotificationService notificationService,
                                 UserRepository userRepository) {
        this.emergencyRepository = emergencyRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    /** Commits the emergency, PENDING history, and admin alert together in an independent transaction. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public EmergencyCase create(CreateEmergencyReportCommand command) {
        AppUser citizen = userRepository.findById(command.citizenId())
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.UNAUTHORIZED, "ACCOUNT_NOT_FOUND",
                        "The authenticated account is unavailable."));
        EmergencyCase report = new EmergencyCase(command.title(), command.description(), command.category(),
                command.location(), command.latitude(), command.longitude(), command.contactNumber(),
                command.administrativeAddress(), command.submissionKey(), citizen);
        EmergencyCase saved = emergencyRepository.saveAndFlush(report);
        statusHistoryRepository.save(new EmergencyStatusHistory(saved, null, EmergencyStatus.PENDING,
                saved.getCitizen(), "Citizen submitted the emergency report."));
        notificationService.notifyRole(Role.ADMIN, NotificationType.NEW_EMERGENCY,
                "New emergency report", "A citizen submitted an emergency report.", saved.getId());
        return saved;
    }
}
