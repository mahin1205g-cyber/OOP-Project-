/**
 * ENUM: TeamLifecycleStatus
 * PURPOSE: Separates a rescue unit’s membership readiness from its live availability.
 * OOP CONCEPTS: A type-safe enum prevents unrelated strings and models valid team lifecycle states.
 * INTERACTION: RescueTeam stores it; assignment services accept only ACTIVE teams.
 * WHY IT EXISTS: Teams below five active members must remain visible but cannot receive new assignments.
 * বাংলা: সদস্যসংখ্যা অনুযায়ী team ACTIVE, NEEDS_MEMBERS অথবা INACTIVE রাখে।
 */
package com.emergency.management.rescue.domain;

public enum TeamLifecycleStatus {
    NEEDS_MEMBERS,
    ACTIVE,
    INACTIVE
}
