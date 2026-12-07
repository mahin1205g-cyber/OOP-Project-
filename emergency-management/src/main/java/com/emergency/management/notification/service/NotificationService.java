/**
 * INTERFACE: NotificationService
 * PURPOSE: Defines persistent in-app notification creation and recipient-scoped reads.
 * OOP CONCEPTS: Abstraction exposes notification operations without exposing persistence details.
 * OOP EXAMPLE: EmergencyReportWriter depends on this interface; Spring can inject DatabaseNotificationService at runtime.
 * INTERACTION: Emergency services call this contract; DatabaseNotificationService implements it.
 * WHY IT EXISTS: Business workflows can notify users without sending false email/SMS delivery claims.
 * বাংলা: database notification তৈরি ও নিজের notification পড়ার abstraction।
 */
package com.emergency.management.notification.service;

import com.emergency.management.notification.domain.NotificationType;
import com.emergency.management.notification.dto.NotificationResponse;
import com.emergency.management.user.AppUser;
import com.emergency.management.user.Role;
import java.util.List;

public interface NotificationService {
    void notifyUser(AppUser recipient, NotificationType type, String title, String message, Long emergencyId);
    void notifyRole(Role role, NotificationType type, String title, String message, Long emergencyId);
    List<NotificationResponse> listForCurrentUser();
    void markRead(Long notificationId);
}
