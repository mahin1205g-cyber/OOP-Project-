/**
 * RECORD: AssignmentRequest
 * PURPOSE: Accepts a target team id for an admin assignment operation.
 * OOP CONCEPTS: Immutable input encapsulation keeps request data separate from entities.
 * INTERACTION: EmergencyAssignmentService verifies that this team exists and remains eligible.
 * WHY IT EXISTS: The browser's team id is only a request; backend checks authorize and validate it.
 * বাংলা: frontend-এ পাঠানো team ID backend-এ পুনরায় যাচাই করার input।
 */
package com.emergency.management.assignment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;


public record AssignmentRequest(@NotNull @Positive Long teamId) {
}
