/**
 * RECORD: CreateEmergencyReportCommand
 * PURPOSE: Carries validated report facts from the workflow service into the atomic persistence writer.
 * OOP CONCEPTS: Immutable data encapsulation keeps request validation separate from transaction execution.
 * INTERACTION: EmergencyReportService creates it after validation; EmergencyReportWriter loads the authenticated
 * citizen by ID and constructs the EmergencyCase with a transaction-managed association.
 * WHY IT EXISTS: A new transaction must not persist a detached AppUser from the request service's transaction.
 * বাংলা: validated report data ও citizen ID writer-এ দেয়, যাতে নতুন transaction-এ managed user দিয়ে entity হয়।
 */
package com.emergency.management.emergency.service;

import com.emergency.management.emergency.domain.AdministrativeAddress;
import com.emergency.management.emergency.domain.EmergencyCategory;
import java.util.UUID;

public record CreateEmergencyReportCommand(String title, String description, EmergencyCategory category,
                                           String location, Double latitude, Double longitude,
                                           String contactNumber, AdministrativeAddress administrativeAddress,
                                           UUID submissionKey, Long citizenId) {
}
