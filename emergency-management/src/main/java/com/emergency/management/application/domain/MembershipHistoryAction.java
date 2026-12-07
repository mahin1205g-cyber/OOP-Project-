/**
 * ENUM: MembershipHistoryAction
 * PURPOSE: Lists the auditable actions recorded for rescue-team membership.
 * OOP CONCEPTS: A closed enum prevents arbitrary history action strings.
 * INTERACTION: TeamMembershipHistory stores actions created by team and application services.
 * WHY IT EXISTS: Membership approvals, removals and leader changes need a consistent audit record.
 * বাংলা: team membership-এর অনুমোদন, অপসারণ ও leader পরিবর্তনের audit action নির্ধারণ করে।
 */
package com.emergency.management.application.domain;

public enum MembershipHistoryAction {
    JOINED,
    REMOVED,
    LEADER_APPOINTED
}
