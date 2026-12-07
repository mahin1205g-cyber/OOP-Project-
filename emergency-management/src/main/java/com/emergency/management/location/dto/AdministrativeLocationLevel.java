/**
 * ENUM: AdministrativeLocationLevel
 * PURPOSE: Limits location lookups to the five supported official hierarchy levels.
 * OOP CONCEPTS: Encapsulation represents a finite set of valid lookup types as a type-safe enum.
 * INTERACTION: AdministrativeLocationController selects this enum before calling AdministrativeLocationService.
 * WHY IT EXISTS: The API should not pass arbitrary provider field names from a request.
 * বাংলা: সরকারি location hierarchy-এর অনুমোদিত স্তরগুলো type-safe ভাবে নির্ধারণ করে।
 */
package com.emergency.management.location.dto;

public enum AdministrativeLocationLevel {
    DIVISION,
    DISTRICT,
    UPAZILA,
    UNION,
    WARD
}
