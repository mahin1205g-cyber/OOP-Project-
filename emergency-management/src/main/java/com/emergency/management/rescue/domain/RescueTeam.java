/**
 * CLASS: RescueTeam
 * PURPOSE: Represents a persisted response unit, its active leader, capacity membership, and availability.
 * OOP CONCEPTS: Encapsulation restricts lifecycle changes to domain methods; associations link the leader and
 * persisted RescueTeamMember records; constructors establish valid draft teams.
 * INTERACTION: Admin management activates teams, EmergencyAssignmentService reserves them, and EmergencyCase
 * associates an assignment with a team.
 * WHY IT EXISTS: Team eligibility and availability must be enforced in both domain behavior and database-backed services.
 * বাংলা: দল, দলনেতা, সদস্যসংখ্যা অনুযায়ী সক্রিয়তা এবং কাজের প্রাপ্যতা ধরে রাখে।
 */
package com.emergency.management.rescue.domain;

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
import jakarta.persistence.OneToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "rescue_teams")
public class RescueTeam {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100)
    private String district;

    @Column(nullable = false, length = 2000)
    private String description = "";

    @Column(nullable = false)
    private boolean eligible;

    @Column(nullable = false)
    private boolean active;

    @Enumerated(EnumType.STRING)
    @Column(name = "team_status", nullable = false, length = 24)
    private TeamLifecycleStatus teamStatus = TeamLifecycleStatus.NEEDS_MEMBERS;

    @Enumerated(EnumType.STRING)
    @Column(name = "availability_status", nullable = false, length = 20)
    private TeamAvailabilityStatus availabilityStatus = TeamAvailabilityStatus.UNAVAILABLE;

    @Column(name = "leader_member_id")
    private Long leaderMemberId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", unique = true)
    private AppUser account;

    // The ArrayList keeps the in-memory aggregate consistent; rescue_team_members remains the database source of truth.
    @OneToMany(mappedBy = "team", fetch = FetchType.LAZY)
    private List<RescueTeamMember> members = new ArrayList<>();

    protected RescueTeam() {
    }

    public RescueTeam(String name, String district) {
        this(name, district, "");
    }

    public RescueTeam(String name, String district, String description) {
        this.name = name;
        this.district = district;
        this.description = description;
        this.eligible = false;
        this.active = false;
        this.availabilityStatus = TeamAvailabilityStatus.UNAVAILABLE;
        this.teamStatus = TeamLifecycleStatus.NEEDS_MEMBERS;
    }

    /** Retains source compatibility for old domain fixtures; an account alone does not activate a team. */
    public RescueTeam(String name, String district, AppUser legacyAccount) {
        this(name, district);
        this.account = legacyAccount;
    }

    /** Activates only when at least five active members and an appointed leader are present. */
    public void activate(RescueTeamMember leader) {
        if (leader == null || leader.getId() == null || leader.getTeam() == null
                || id == null || !id.equals(leader.getTeam().getId())) {
            throw new IllegalArgumentException("The team leader must be a member of this rescue team.");
        }
        if (activeMemberCount() < 5 || !leader.isActive()) {
            throw new IllegalStateException("A rescue team needs at least five active members and an active leader.");
        }
        this.teamStatus = TeamLifecycleStatus.NEEDS_MEMBERS;
        appointLeader(leader);
        refreshMembershipStatus();
    }

    /** Adds an already-linked JPA member to this aggregate's ArrayList, with real contains/add/size checks. */
    public void addMember(RescueTeamMember member) {
        if (member == null || member.getTeam() != this) throw new IllegalArgumentException("Member must belong to this team.");
        if (members.contains(member)) return;
        if (member.isActive() && activeMemberCount() >= 30) {
            throw new IllegalStateException("A rescue team cannot have more than thirty active members.");
        }
        members.add(member);
        refreshMembershipStatus();
    }

    /** Removes a member from the in-memory aggregate; the inactive database row remains for membership history. */
    public boolean removeMember(RescueTeamMember member) {
        boolean removed = members.remove(member);
        if (removed) refreshMembershipStatus();
        return removed;
    }

    public boolean containsMember(AppUser account) {
        if (account == null) return false;
        for (RescueTeamMember member : members) {
            if (member.getMember().getId() != null && member.getMember().getId().equals(account.getId())) return true;
        }
        return false;
    }

    public int activeMemberCount() {
        int count = 0;
        for (RescueTeamMember member : members) if (member.isActive()) count++;
        return count;
    }

    public void appointLeader(RescueTeamMember leader) {
        if (leader == null || leader.getId() == null || leader.getTeam() == null
                || id == null || !id.equals(leader.getTeam().getId()) || !leader.isActive()) {
            throw new IllegalArgumentException("The team leader must be an active member of this rescue team.");
        }
        this.leaderMemberId = leader.getId();
        this.account = leader.getMember();
        refreshMembershipStatus();
    }

    /** Reconciles lifecycle/assignment eligibility from active ArrayList membership and the appointed leader. */
    public void refreshMembershipStatus() {
        if (teamStatus == TeamLifecycleStatus.INACTIVE) return;
        if (activeMemberCount() < 5 || !hasActiveLeader()) {
            this.teamStatus = TeamLifecycleStatus.NEEDS_MEMBERS;
            this.active = false;
            this.eligible = false;
            this.availabilityStatus = TeamAvailabilityStatus.UNAVAILABLE;
            return;
        }
        this.teamStatus = TeamLifecycleStatus.ACTIVE;
        this.active = true;
        if (this.availabilityStatus == TeamAvailabilityStatus.UNAVAILABLE) {
            this.availabilityStatus = TeamAvailabilityStatus.AVAILABLE;
        }
        this.eligible = this.availabilityStatus == TeamAvailabilityStatus.AVAILABLE;
    }

    private boolean hasActiveLeader() {
        if (leaderMemberId == null) return false;
        for (RescueTeamMember member : members) {
            if (leaderMemberId.equals(member.getId()) && member.isActive()) return true;
        }
        return false;
    }

    public void deactivate() {
        this.active = false;
        this.eligible = false;
        this.availabilityStatus = TeamAvailabilityStatus.UNAVAILABLE;
        this.teamStatus = TeamLifecycleStatus.INACTIVE;
    }

    public void markBusy() {
        requireActive();
        this.availabilityStatus = TeamAvailabilityStatus.BUSY;
        this.eligible = false;
    }

    public void markAvailable() {
        requireActive();
        this.availabilityStatus = TeamAvailabilityStatus.AVAILABLE;
        this.eligible = true;
    }

    public void markUnavailable() {
        requireActive();
        this.availabilityStatus = TeamAvailabilityStatus.UNAVAILABLE;
        this.eligible = false;
    }

    private void requireActive() {
        if (!active) throw new IllegalStateException("An inactive rescue team has no availability status.");
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDistrict() { return district; }
    public String getDescription() { return description; }
    public boolean isEligible() { return eligible; }
    public boolean isActive() { return active; }
    public TeamLifecycleStatus getTeamStatus() { return teamStatus; }
    public TeamAvailabilityStatus getAvailabilityStatus() { return availabilityStatus; }
    public Long getLeaderMemberId() { return leaderMemberId; }
    public AppUser getAccount() { return account; }
    public List<RescueTeamMember> getMembers() { return Collections.unmodifiableList(members); }
}
