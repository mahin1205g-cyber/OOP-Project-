/**
 * ENUM: AssignmentAction
 * PURPOSE: Identifies each recorded team assignment change.
 * OOP CONCEPTS: A finite type encapsulates allowed history actions.
 * INTERACTION: AssignmentHistory stores actions created by EmergencyAssignmentService.
 * WHY IT EXISTS: Assignment and reassignment history must remain readable and auditable.
 * বাংলা: দল বরাদ্দের প্রতিটি পরিবর্তনের ধরন এই enum-এ থাকে।
 */
package com.emergency.management.assignment.domain;


public enum AssignmentAction {
    ASSIGNED,
    REASSIGNED,
    CANCELLED
}
