/**
 * RECORD: RescueTeamCapacityResponse
 * PURPOSE: Summarizes registered team/member limits and active availability counts for administrators.
 * OOP CONCEPTS: Immutable projection encapsulates aggregate values without exposing database entities.
 * INTERACTION: RescueTeamManagementService builds it from team and account repository counts.
 * WHY IT EXISTS: Admins need to see the 20-team and 100-member capacity before creating records.
 * বাংলা: মোট team/member capacity এবং active/available/busy সংখ্যা দেখায়।
 */
package com.emergency.management.rescue.dto;

public record RescueTeamCapacityResponse(long totalTeams, long totalMembers, long activeTeams,
                                         long availableTeams, long busyTeams) {
}
