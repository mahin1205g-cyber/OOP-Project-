/**
 * RECORD: CitizenEmergencyRequest
 * PURPOSE: Validates a citizen report, required Bangladesh contact number, manual address, and optional coordinates.
 * OOP CONCEPTS: Immutable request encapsulation separates HTTP input from the domain entity; composition contains
 * AdministrativeAddressDetails rather than flat unrelated fields.
 * INTERACTION: EmergencyReportService associates it with the authenticated citizen from SecurityContext.
 * WHY IT EXISTS: A client cannot choose the report owner or rescue-team assignment, and retries have an idempotency key.
 * বাংলা: নাগরিকের report data নেয়; owner server থেকে আসে এবং ঠিকানা/স্থানাঙ্ক validation আলাদা থাকে।
 */
package com.emergency.management.emergency.dto;

import com.emergency.management.emergency.domain.EmergencyCategory;
import com.emergency.management.location.dto.AdministrativeAddressDetails;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import java.util.UUID;


public record CitizenEmergencyRequest(
        @NotBlank @Size(max = 140) String title,
        @NotBlank @Size(max = 4000) String description,
        @NotNull EmergencyCategory category,
        @NotBlank @Size(max = 300) String location,
        @NotBlank @Pattern(regexp = "(?:\\+8801[0-9]{9}|01[0-9]{9})") String contactNumber,
        @DecimalMin("20.0") @DecimalMax("27.0") Double latitude,
        @DecimalMin("88.0") @DecimalMax("93.0") Double longitude,
        @Valid AdministrativeAddressDetails administrativeAddress,
        @NotNull UUID submissionKey) {
}
