/**
 * RECORD: RescueTeamApplicationResponse
 * PURPOSE: Exposes safe team proposal details to authorized Admin reviewers.
 * OOP CONCEPTS: The record provides immutable encapsulation and projects applicant/team fields without credentials.
 * INTERACTION: RescueTeamApplicationService maps each stored application into this response.
 * WHY IT EXISTS: Admins need proposal details to approve a real team and its first leader.
 * বাংলা: credential ছাড়া rescue team প্রস্তাব ও আবেদনকারীর review তথ্য দেখায়।
 */
package com.emergency.management.application.dto;

import com.emergency.management.application.domain.ApplicationStatus;
import java.time.Instant;

public record RescueTeamApplicationResponse(Long id, String fullName, String username, String email,
        String mobileNumber, String reason, ApplicationStatus status, Instant submittedAt,
        String rejectionReason, String proposedTeamName, String district, String teamDescription,
        String leaderInformation) { }
