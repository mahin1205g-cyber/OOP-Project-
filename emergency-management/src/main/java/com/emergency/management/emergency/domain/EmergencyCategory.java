/**
 * ENUM: EmergencyCategory
 * PURPOSE: Restricts citizen report categories to the project-approved set.
 * OOP CONCEPTS: Type safety limits categories to declared constants instead of unvalidated strings.
 * INTERACTION: EmergencyCase stores a category selected in CitizenEmergencyRequest.
 * WHY IT EXISTS: Reports and UI labels use one consistent category vocabulary.
 * বাংলা: জরুরি প্রতিবেদনের অনুমোদিত ধরনগুলো এই enum-এ নির্দিষ্ট।
 */
package com.emergency.management.emergency.domain;


public enum EmergencyCategory {
    FLOOD,
    FIRE,
    CYCLONE,
    EARTHQUAKE,
    OTHER
}
