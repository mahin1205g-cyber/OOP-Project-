/**
 * CLASS: AppUser
 * PURPOSE: Stores one account role without National ID and preserves the rescue-team leader association.
 * OOP CONCEPTS: Inheritance reuses AbstractAccount identity/security behavior; overriding getRole() returns the
 * stored Role, which AbstractAccount uses polymorphically; a one-to-one association links the team account.
 * OOP EXAMPLE: new AppUser(..., Role.ADMIN).getAuthorities() resolves to ROLE_ADMIN through the overridden method.
 * INTERACTION: AuthService creates citizens, AccountDetailsService loads accounts, and RescueTeamMember links staff.
 * WHY IT EXISTS: Authentication and authorization use the account role saved in the database; all ADMIN accounts
 * receive the same authority.
 * বাংলা: NID ছাড়া account role ও rescue team-এর সম্পর্ক পরিচালনা করে।
 */
package com.emergency.management.user;

import com.emergency.management.rescue.domain.RescueTeam;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;


@Entity
@Table(name = "app_users")
public class AppUser extends AbstractAccount {
    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private Role role;

    @OneToOne(mappedBy = "account", fetch = FetchType.LAZY)
    private RescueTeam rescueTeam;

    protected AppUser() {
        super();
    }

    public AppUser(String username, String fullName, String email, String mobileNumber,
                   String passwordHash, Role role) {
        super(username, fullName, email, mobileNumber, passwordHash);
        this.role = role;
    }

    @Override
    public Role getRole() { return role; }

    public RescueTeam getRescueTeam() { return rescueTeam; }

    public void changeRoleAfterApplicationApproval(Role approvedRole) {
        if (approvedRole != Role.RESCUE_TEAM) {
            throw new IllegalArgumentException("Application approval can assign RESCUE_TEAM accounts only.");
        }
        this.role = approvedRole;
    }
}
