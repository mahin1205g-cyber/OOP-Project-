/**
 * RECORD: TeamJoinApplicationResponse
 * PURPOSE: Exposes team-scoped member application details without password data.
 * OOP CONCEPTS: Immutable projection prevents entity serialization and credential exposure.
 * INTERACTION: TeamJoinApplicationService returns it only to the selected team leader.
 * WHY IT EXISTS: Leaders need applicant facts and decision state for membership review.
 * বাংলা: selected team leader-কে নিরাপদ join application তথ্য দেখায়।
 */
package com.emergency.management.application.dto;

import com.emergency.management.application.domain.ApplicationStatus;
import java.time.Instant;

public record TeamJoinApplicationResponse(Long id, Long teamId, String teamName, String fullName,
        String username, String email, String mobileNumber, String reason, ApplicationStatus status,
        Instant submittedAt, String rejectionReason) { }
