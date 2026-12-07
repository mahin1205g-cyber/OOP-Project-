/**
 * RECORD: ApplicationDecisionRequest
 * PURPOSE: Carries the required reason for an application rejection.
 * OOP CONCEPTS: Immutable record encapsulates the decision input separately from application entities.
 * INTERACTION: Review controllers pass it to services, which use the authenticated reviewer identity.
 * WHY IT EXISTS: A rejection must have an auditable explanation; the client cannot provide reviewer IDs.
 * বাংলা: reject করার কারণ পাঠায়; reviewer ID server নির্ধারণ করে।
 */
package com.emergency.management.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ApplicationDecisionRequest(@NotBlank @Size(min = 5, max = 1000) String reason) { }
