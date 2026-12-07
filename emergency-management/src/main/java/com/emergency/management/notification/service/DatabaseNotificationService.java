/**
 * CLASS: DatabaseNotificationService
 * PURPOSE: Implements persistent notifications and protects each user's read/unread inbox.
 * OOP CONCEPTS: Implements NotificationService (method overriding and runtime polymorphism), encapsulates repository
 * rules, and receives collaborators through constructor-based dependency injection.
 * OOP EXAMPLE: A caller invokes notifyUser() through NotificationService; this implementation handles the call by saving Notification.
 * INTERACTION: Emergency workflows call notify methods; NotificationController serves the current user's inbox.
 * WHY IT EXISTS: SERMS must persist real in-app events without claiming unconfigured external delivery.
 * বাংলা: notification database-এ রাখে এবং authenticated user-এর inbox-ই দেখায়।
 */
package com.emergency.management.notification.service;

import com.emergency.management.notification.domain.Notification;
import com.emergency.management.notification.domain.NotificationType;
import com.emergency.management.notification.dto.NotificationResponse;
import com.emergency.management.notification.repository.NotificationRepository;
import com.emergency.management.security.AuthenticatedUserService;
import com.emergency.management.shared.exception.BusinessRuleException;
import com.emergency.management.user.AppUser;
import com.emergency.management.user.Role;
import com.emergency.management.user.UserRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DatabaseNotificationService implements NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final AuthenticatedUserService authenticatedUserService;

    public DatabaseNotificationService(NotificationRepository notificationRepository,
                                        UserRepository userRepository,
                                        AuthenticatedUserService authenticatedUserService) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.authenticatedUserService = authenticatedUserService;
    }

    @Override
    @Transactional
    public void notifyUser(AppUser recipient, NotificationType type, String title, String message, Long emergencyId) {
        notificationRepository.save(new Notification(recipient, type, title, message, emergencyId));
    }

    @Override
    @Transactional
    // Broadcast only to enabled accounts with the requested stored role.
    public void notifyRole(Role role, NotificationType type, String title, String message, Long emergencyId) {
        userRepository.findAllByRoleAndEnabledTrue(role).forEach(account ->
                notificationRepository.save(new Notification(account, type, title, message, emergencyId)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> listForCurrentUser() {
        AppUser recipient = authenticatedUserService.requireCurrentUser();
        return notificationRepository.findAllByRecipientOrderByCreatedAtDesc(recipient).stream()
                .map(this::toResponse).toList();
    }

    @Override
    @Transactional
    // Resolve the recipient from the authenticated session before changing its read state.
    public void markRead(Long notificationId) {
        AppUser recipient = authenticatedUserService.requireCurrentUser();
        Notification notification = notificationRepository.findByIdAndRecipient(notificationId, recipient)
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.NOT_FOUND, "NOTIFICATION_NOT_FOUND",
                        "Notification was not found."));
        notification.markRead(Instant.now());
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(notification.getId(), notification.getType(), notification.getTitle(),
                notification.getMessage(), notification.getEmergencyId(), notification.getCreatedAt(), notification.isRead());
    }
}
