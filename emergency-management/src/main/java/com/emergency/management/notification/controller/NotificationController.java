/**
 * CLASS: NotificationController
 * PURPOSE: Exposes the authenticated account's in-app notifications and read action.
 * OOP CONCEPTS: Encapsulates HTTP routes and constructor-injects the NotificationService abstraction.
 * INTERACTION: Delegates all recipient checks and persistence to DatabaseNotificationService.
 * WHY IT EXISTS: Citizens, admins, and rescue teams need one secure, role-neutral inbox endpoint.
 * বাংলা: authenticated user-এর নিজের notification দেখায় এবং read করে।
 */
package com.emergency.management.notification.controller;

import com.emergency.management.notification.dto.NotificationResponse;
import com.emergency.management.notification.service.NotificationService;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("isAuthenticated()")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<NotificationResponse> listMine() {
        return notificationService.listForCurrentUser();
    }

    @PatchMapping("/{notificationId}/read")
    public void markRead(@PathVariable Long notificationId) {
        notificationService.markRead(notificationId);
    }
}
