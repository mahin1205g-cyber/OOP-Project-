/**
 * ENTITY: TeamMembershipHistory
 * PURPOSE: Records who changed a member’s relationship to a rescue team and when.
 * OOP CONCEPTS: Encapsulation makes history immutable after construction; associations link team, member and actor.
 * INTERACTION: TeamJoinApplicationService and TeamLeaderService persist this audit record in their transactions.
 * WHY IT EXISTS: Membership decisions must remain traceable after a member is removed or re-joins.
 * বাংলা: কোন account কখন team membership বদলেছে তার স্থায়ী ইতিহাস রাখে।
 */
package com.emergency.management.application.domain;

import com.emergency.management.rescue.domain.RescueTeam;
import com.emergency.management.rescue.domain.RescueTeamMember;
import com.emergency.management.user.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "team_membership_history")
public class TeamMembershipHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false)
    private RescueTeam team;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private RescueTeamMember member;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "performed_by_id", nullable = false)
    private AppUser performedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private MembershipHistoryAction action;

    @Column(nullable = false, updatable = false)
    private Instant performedAt;

    @Column(length = 1000)
    private String note;

    protected TeamMembershipHistory() { }

    public TeamMembershipHistory(RescueTeam team, RescueTeamMember member, AppUser performedBy,
            MembershipHistoryAction action, String note) {
        this.team = team;
        this.member = member;
        this.performedBy = performedBy;
        this.action = action;
        this.note = note;
        this.performedAt = Instant.now();
    }

    public Long getId() { return id; }
    public RescueTeam getTeam() { return team; }
    public RescueTeamMember getMember() { return member; }
    public AppUser getPerformedBy() { return performedBy; }
    public MembershipHistoryAction getAction() { return action; }
    public Instant getPerformedAt() { return performedAt; }
    public String getNote() { return note; }
}
