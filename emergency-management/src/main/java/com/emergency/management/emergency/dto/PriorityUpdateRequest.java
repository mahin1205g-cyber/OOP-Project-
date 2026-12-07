/**
 * RECORD: PriorityUpdateRequest
 * PURPOSE: Validates an ADMIN-submitted priority value.
 * OOP CONCEPTS: Immutable typed input uses the EmergencyPriority enum, not an arbitrary string.
 * INTERACTION: AdminEmergencyService applies it through EmergencyCase.changePriority().
 * WHY IT EXISTS: Citizens and rescue staff must not set emergency priority.
 * বাংলা: admin-এর জন্য নির্দিষ্ট priority enum-সহ request।
 */
package com.emergency.management.emergency.dto;

import com.emergency.management.emergency.domain.EmergencyPriority;
import jakarta.validation.constraints.NotNull;

public record PriorityUpdateRequest(@NotNull EmergencyPriority priority) { }
