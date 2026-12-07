/**
 * RECORD: AdminEmergencyDetailsResponse
 * PURPOSE: Packages complete admin-only report details with status, progress, and assignment histories.
 * OOP CONCEPTS: Composition groups independent immutable projections without returning JPA entities.
 * INTERACTION: AdminEmergencyService builds it; the controller protects it with ADMIN authorization.
 * WHY IT EXISTS: Admin review needs details and audit records in one scoped response.
 * বাংলা: admin-এর বিস্তারিত report view-তে status, progress ও assignment history দেয়।
 */
package com.emergency.management.emergency.dto;

import com.emergency.management.assignment.dto.AssignmentHistoryResponse;
import java.util.List;

public record AdminEmergencyDetailsResponse(AdminEmergencyQueueItem report,
                                            List<EmergencyStatusHistoryResponse> statusHistory,
                                            List<EmergencyProgressUpdateResponse> progressUpdates,
                                            List<AssignmentHistoryResponse> assignmentHistory) { }
