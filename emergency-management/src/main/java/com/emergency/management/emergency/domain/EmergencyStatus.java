/**
 * ENUM: EmergencyStatus
 * PURPOSE: Represents the complete allowed lifecycle from citizen submission through rescue resolution.
 * OOP CONCEPTS: Type safety limits status values to declared constants; EmergencyCase methods enforce legal transitions.
 * INTERACTION: AdminEmergencyService, EmergencyAssignmentService, and RescueProgressService request changes.
 * WHY IT EXISTS: Database and APIs cannot accept arbitrary lifecycle strings or illegal transitions.
 * বাংলা: প্রতিবেদন জমা থেকে উদ্ধার শেষ হওয়া পর্যন্ত নির্দিষ্ট অবস্থা নিয়ন্ত্রণ করে।
 */
package com.emergency.management.emergency.domain;


public enum EmergencyStatus {
    PENDING,
    APPROVED,
    ASSIGNED,
    ACCEPTED,
    IN_PROGRESS,
    RESOLVED,
    REJECTED
}
