/**
 * RECORD: AdminEmergencyQueueItem
 * PURPOSE: Combines report facts and citizen contact details for the ADMIN-only queue.
 * OOP CONCEPTS: Immutable record composition keeps admin data separate from ordinary report responses.
 * INTERACTION: AdminEmergencyService creates it for the role-protected queue endpoint.
 * WHY IT EXISTS: The frontend needs citizen details without widening citizen/rescue response data.
 * বাংলা: শুধু admin queue-তে report ও citizen যোগাযোগের তথ্য একত্রে দেয়।
 */
package com.emergency.management.emergency.dto;

public record AdminEmergencyQueueItem(EmergencyResponse emergency, String citizenUsername,
                                      String citizenFullName, String citizenEmail, String citizenMobileNumber) { }
