/**
 * RECORD: RejectionRequest
 * PURPOSE: Requires a clear reason when an ADMIN rejects a pending emergency.
 * OOP CONCEPTS: Immutable validated request encapsulates the single decision explanation.
 * INTERACTION: AdminEmergencyService records the reason with the lifecycle event.
 * WHY IT EXISTS: A rejected report must have an auditable reason for citizen tracking.
 * বাংলা: report প্রত্যাখ্যানের কারণ বাধ্যতামূলকভাবে নেয়।
 */
package com.emergency.management.emergency.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectionRequest(@NotBlank @Size(max = 1000) String reason) { }
