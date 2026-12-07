/**
 * ENTITY: TeamJoinApplication
 * PURPOSE: Persists a person’s request to join one selected rescue team.
 * OOP CONCEPTS: Inheritance reuses encapsulated applicant and review behavior; association binds the application to one team.
 * INTERACTION: The assigned team leader reviews it; approval creates an account and active membership atomically.
 * WHY IT EXISTS: Rescue membership must be reviewed and limited to one team with a thirty-member maximum.
 * বাংলা: নির্দিষ্ট rescue team-এ যোগ দেওয়ার pending আবেদন সংরক্ষণ করে।
 */
package com.emergency.management.application.domain;

import com.emergency.management.rescue.domain.RescueTeam;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import com.emergency.management.user.AppUser;

@Entity
@Table(name = "team_join_applications")
public class TeamJoinApplication extends AbstractAccountApplication {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false)
    private RescueTeam team;

    protected TeamJoinApplication() { }

    public TeamJoinApplication(String fullName, String username, String email, String mobileNumber,
            String passwordHash, String reason, RescueTeam team, AppUser applicantAccount) {
        super(fullName, username, email, mobileNumber, passwordHash, reason, applicantAccount);
        this.team = team;
    }

    public RescueTeam getTeam() { return team; }
}
