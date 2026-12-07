/**
 * RECORD: EmergencyProgressUpdateResponse
 * PURPOSE: Exposes an attributable rescue-team progress note and timestamp.
 * OOP CONCEPTS: Immutable record values encapsulate a view separate from the progress entity.
 * INTERACTION: EmergencyReportService maps EmergencyProgressUpdate records for citizen/admin tracking.
 * WHY IT EXISTS: Readers must see the real rescue notes without modifying them.
 * বাংলা: উদ্ধারকারী দলের বাস্তব note ও সময় tracking-এ দেখায়।
 */
package com.emergency.management.emergency.dto;

import com.emergency.management.emergency.domain.EmergencyStatus;
import java.time.Instant;

public record EmergencyProgressUpdateResponse(Long id, EmergencyStatus status, String note,
                                              String updatedBy, Instant updatedAt) { }
