/**
 * ENUM: TeamAvailabilityStatus
 * PURPOSE: Defines the operational availability states used by rescue team assignment.
 * OOP CONCEPTS: A Java enum provides a closed, type-safe set of values instead of unvalidated strings.
 * INTERACTION: RescueTeam stores this value and admin/assignment services apply its transitions.
 * WHY IT EXISTS: The system must distinguish teams ready for work from busy or administratively unavailable teams.
 * বাংলা: rescue team-এর AVAILABLE, BUSY ও UNAVAILABLE অবস্থা নির্ধারণ করে।
 */
package com.emergency.management.rescue.domain;

public enum TeamAvailabilityStatus {
    AVAILABLE,
    BUSY,
    UNAVAILABLE
}
