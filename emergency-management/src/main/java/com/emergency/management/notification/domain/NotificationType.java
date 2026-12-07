/**
 * ENUM: NotificationType
 * PURPOSE: Defines the server-generated notification events used by SERMS workflows.
 * OOP CONCEPTS: A finite enum prevents clients from inventing notification categories.
 * INTERACTION: Notification stores one type and DatabaseNotificationService creates it after business events.
 * WHY IT EXISTS: In-app messages must distinguish review, assignment, and rescue progress events.
 * বাংলা: SERMS-এর notification event-এর নির্দিষ্ট ধরন রাখে।
 */
package com.emergency.management.notification.domain;

public enum NotificationType {
    NEW_EMERGENCY,
    EMERGENCY_APPROVED,
    EMERGENCY_REJECTED,
    TEAM_ASSIGNED,
    TEAM_REASSIGNED,
    ASSIGNMENT_ACCEPTED,
    RESCUE_STARTED,
    EMERGENCY_RESOLVED,
    ADMIN_APPLICATION_SUBMITTED,
    RESCUE_TEAM_APPLICATION_SUBMITTED,
    TEAM_JOIN_APPLICATION_SUBMITTED
}
