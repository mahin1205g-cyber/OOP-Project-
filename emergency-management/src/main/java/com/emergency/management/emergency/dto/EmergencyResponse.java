/**
 * RECORD: EmergencyResponse
 * PURPOSE: Returns authorized report/contact details and the structured location snapshot without serializing JPA entities.
 * OOP CONCEPTS: Immutable projection encapsulates an API view independent of persistence shape.
 * INTERACTION: EmergencyReportService maps EmergencyCase and its composed AdministrativeAddress into this view.
 * WHY IT EXISTS: Citizen ownership, admin routes, and assigned-team checks limit who receives the contact number.
 * বাংলা: owner citizen, admin এবং assigned team-ই জরুরি contact number পায়।
 */
package com.emergency.management.emergency.dto;

import com.emergency.management.emergency.domain.EmergencyCategory;
import com.emergency.management.emergency.domain.EmergencyStatus;
import com.emergency.management.emergency.domain.EmergencyPriority;
import com.emergency.management.location.dto.AdministrativeAddressDetails;
import java.time.Instant;


public record EmergencyResponse(Long id, String title, String description, EmergencyCategory category,
                                EmergencyStatus status, EmergencyPriority priority, String location,
                                String contactNumber,
                                Double latitude, Double longitude, String rejectionReason,
                                Instant submittedAt, String assignedTeamName,
                                AdministrativeAddressDetails administrativeAddress) {
}
