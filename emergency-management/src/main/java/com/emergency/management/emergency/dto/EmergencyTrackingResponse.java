/**
 * RECORD: EmergencyTrackingResponse
 * PURPOSE: Combines one authorized report view with persisted status and progress history.
 * OOP CONCEPTS: Composition joins immutable response objects rather than exposing entity relationships.
 * INTERACTION: EmergencyReportService builds it after checking the caller owns or may view the report.
 * WHY IT EXISTS: Citizen tracking shows actual events, assigned team, and status in one response.
 * বাংলা: report-এর সঙ্গে database-এর আসল progress timeline একত্রে ফেরত দেয়।
 */
package com.emergency.management.emergency.dto;

import java.util.List;

public record EmergencyTrackingResponse(EmergencyResponse emergency,
                                        List<EmergencyStatusHistoryResponse> statusHistory,
                                        List<EmergencyProgressUpdateResponse> progressUpdates) { }
