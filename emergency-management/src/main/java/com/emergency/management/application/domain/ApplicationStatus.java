/**
 * ENUM: ApplicationStatus
 * PURPOSE: Defines the only review states for account and team applications.
 * OOP CONCEPTS: Encapsulation through a closed enum prevents unvalidated status strings.
 * INTERACTION: Application entities store it; review services move PENDING applications to APPROVED or REJECTED.
 * WHY IT EXISTS: The approval workflow must be explicit and consistent in Java and PostgreSQL.
 * বাংলা: আবেদন Pending, Approved অথবা Rejected—এই নির্দিষ্ট অবস্থা রাখে।
 */
package com.emergency.management.application.domain;

public enum ApplicationStatus {
    PENDING,
    APPROVED,
    REJECTED
}
