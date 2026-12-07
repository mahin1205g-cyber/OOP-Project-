/**
 * CLASS: TeamCapacityGuard
 * PURPOSE: Maps the single database row used to serialize team and member capacity checks.
 * OOP CONCEPTS: Encapsulation hides the persisted lock key; a constructor creates the known singleton identity.
 * INTERACTION: TeamCapacityGuardRepository locks row 1 before RescueTeamManagementService checks system limits.
 * WHY IT EXISTS: Concurrent admin requests must not exceed the 20-team or 100-member caps.
 * বাংলা: একই সময়ে admin request এলেও capacity সীমা অতিক্রম ঠেকাতে database lock row।
 */
package com.emergency.management.rescue.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "rescue_team_capacity_guard")
public class TeamCapacityGuard {
    @Id
    private Integer id;

    protected TeamCapacityGuard() {
    }

    public TeamCapacityGuard(Integer id) {
        this.id = id;
    }

    public Integer getId() { return id; }
}
