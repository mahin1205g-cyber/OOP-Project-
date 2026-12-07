/**
 * RECORD: EmergencyProgressRequest
 * PURPOSE: Accepts a team progress note and target status for an assigned report.
 * OOP CONCEPTS: Immutable request encapsulation; typed status limits values to the emergency lifecycle enum.
 * INTERACTION: RescueProgressService checks the authenticated team's assignment before applying it.
 * WHY IT EXISTS: A client cannot transfer assignment ownership through a progress update.
 * বাংলা: দল শুধু assigned report-এর progress ও status update করতে পারে।
 */
package com.emergency.management.emergency.dto;

import com.emergency.management.emergency.domain.EmergencyStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


public record EmergencyProgressRequest(
        @NotNull EmergencyStatus status,
        @NotBlank @Size(max = 1000) String note) {
}
