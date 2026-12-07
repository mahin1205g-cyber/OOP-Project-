/**
 * RECORD: NotificationResponse
 * PURPOSE: Returns one safe in-app notification projection to its authenticated recipient.
 * OOP CONCEPTS: Immutable record encapsulates response values without exposing account entities.
 * INTERACTION: DatabaseNotificationService maps persisted notifications into this type.
 * WHY IT EXISTS: Frontend notification lists should not serialize JPA relations.
 * বাংলা: JPA entity না পাঠিয়ে account-এর নিজের notification response দেয়।
 */
package com.emergency.management.notification.dto;

import com.emergency.management.notification.domain.NotificationType;
import java.time.Instant;

public record NotificationResponse(Long id, NotificationType type, String title, String message,
                                   Long emergencyId, Instant createdAt, boolean read) { }
