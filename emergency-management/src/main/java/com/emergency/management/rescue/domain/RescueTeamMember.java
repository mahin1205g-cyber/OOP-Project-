/**
 * CLASS: RescueTeamMember
 * PURPOSE: Links one real registered RESCUE_TEAM account to a rescue unit and records active membership.
 * OOP CONCEPTS: Encapsulation protects membership state; associations connect AppUser and RescueTeam; the domain
 * constructor receives both related objects, while activate()/deactivate() control state changes.
 * OOP EXAMPLE: RescueTeamManagementService constructs the membership link, then the member methods change its state.
 * INTERACTION: RescueTeamManagementService creates and activates members; RescueProgressService resolves the
 * authenticated member's active team; assignment notifications target its active members.
 * WHY IT EXISTS: Team capacity and one-active-team-per-member rules require explicit persisted membership.
 * বাংলা: বাস্তব rescue account-কে দলের সদস্য হিসেবে যুক্ত ও সক্রিয় রাখে।
 */
package com.emergency.management.rescue.domain;

import com.emergency.management.user.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "rescue_team_members")
public class RescueTeamMember {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false)
    private RescueTeam team;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private AppUser member;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private Instant joinedAt;

    protected RescueTeamMember() {
    }

    public RescueTeamMember(RescueTeam team, AppUser member) {
        this.team = team;
        this.member = member;
        this.active = false;
        this.joinedAt = Instant.now();
    }

    public void activate() { this.active = true; }
    public void deactivate() { this.active = false; }
    public Long getId() { return id; }
    public RescueTeam getTeam() { return team; }
    public AppUser getMember() { return member; }
    public boolean isActive() { return active; }
    public Instant getJoinedAt() { return joinedAt; }
}
