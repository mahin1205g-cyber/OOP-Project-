/**
 * ENTITY: RescueTeamApplication
 * PURPOSE: Stores a proposed rescue unit and its applicant, who becomes the proposed first leader if approved.
 * OOP CONCEPTS: Inheritance reuses private applicant/review state; encapsulation protects application status.
 * INTERACTION: RescueTeamApplicationService creates the team and leader account in one approval transaction.
 * WHY IT EXISTS: New teams need a reviewed proposal, unique name and real initial leader account.
 * বাংলা: যাচাইকৃত rescue team প্রস্তাব ও প্রস্তাবিত দলনেতার আবেদন রাখে।
 */
package com.emergency.management.application.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import com.emergency.management.user.AppUser;

@Entity
@Table(name = "rescue_team_applications")
public class RescueTeamApplication extends AbstractAccountApplication {
    @Column(name = "proposed_team_name", nullable = false, length = 100)
    private String proposedTeamName;

    @Column(name = "district", nullable = false, length = 100)
    private String district;

    @Column(name = "team_description", nullable = false, length = 2000)
    private String teamDescription;

    @Column(name = "leader_information", nullable = false, length = 1000)
    private String leaderInformation;

    protected RescueTeamApplication() { }

    public RescueTeamApplication(String fullName, String username, String email, String mobileNumber,
            String passwordHash, String reason, String proposedTeamName, String district,
            String teamDescription, String leaderInformation, AppUser applicantAccount) {
        super(fullName, username, email, mobileNumber, passwordHash, reason, applicantAccount);
        this.proposedTeamName = proposedTeamName;
        this.district = district;
        this.teamDescription = teamDescription;
        this.leaderInformation = leaderInformation;
    }

    public String getProposedTeamName() { return proposedTeamName; }
    public String getDistrict() { return district; }
    public String getTeamDescription() { return teamDescription; }
    public String getLeaderInformation() { return leaderInformation; }
}
