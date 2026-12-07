/**
 * ENUM: EmergencyPriority
 * PURPOSE: Defines the four admin-controlled urgency levels for an emergency.
 * OOP CONCEPTS: A finite type prevents arbitrary priority strings from entering the domain model.
 * INTERACTION: EmergencyCase stores it and AdminEmergencyService changes it after authorization.
 * WHY IT EXISTS: The admin queue needs a consistent, validated way to sort urgent cases.
 * বাংলা: জরুরি ঘটনার গুরুত্ব admin-এর মাধ্যমে চারটি নির্দিষ্ট মানে রাখা হয়।
 */
package com.emergency.management.emergency.domain;

public enum EmergencyPriority {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}
