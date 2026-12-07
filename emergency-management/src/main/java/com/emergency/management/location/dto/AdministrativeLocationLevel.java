/**
 * ENUM: AdministrativeLocationLevel
 * PURPOSE: Limits location lookups to the five supported official hierarchy levels.
 * OOP CONCEPTS: Type safety limits lookup types to the five declared enum constants.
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
