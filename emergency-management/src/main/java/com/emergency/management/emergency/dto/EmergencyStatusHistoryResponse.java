/**
 * RECORD: EmergencyStatusHistoryResponse
 * PURPOSE: Exposes one persisted lifecycle change as safe tracking data.
 * OOP CONCEPTS: Immutable record components encapsulate event data without serializing JPA entities.
 * INTERACTION: EmergencyReportService maps EmergencyStatusHistory objects into this response.
 * WHY IT EXISTS: Tracking UIs need actual status times and actor labels.
 * বাংলা: history entity না পাঠিয়ে status timeline-এর নিরাপদ তথ্য দেয়।
 */
package com.emergency.management.emergency.dto;

import com.emergency.management.emergency.domain.EmergencyStatus;
import java.time.Instant;

public record EmergencyStatusHistoryResponse(Long id, EmergencyStatus previousStatus, EmergencyStatus status,
                                             String changedBy, String note, Instant changedAt) { }
