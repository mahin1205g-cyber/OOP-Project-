/**
 * CLASS: AssignmentHistory
 * PURPOSE: Records which admin changed a report's team, the prior/new team, and the time.
 * OOP CONCEPTS: Encapsulation makes audit entries immutable after construction; associations link actor,
 * emergency, and team without copying account details into history.
 * INTERACTION: EmergencyAssignmentService creates rows in the same transaction as each assignment change.
 * WHY IT EXISTS: Admin assignment, reassignment, and cancellation must remain auditable.
 * বাংলা: কে, কখন, কোন জরুরি প্রতিবেদনে দল বরাদ্দ বদলেছেন তার audit history।
 */
package com.emergency.management.assignment.domain;

import com.emergency.management.emergency.domain.EmergencyCase;
import com.emergency.management.rescue.domain.RescueTeam;
import com.emergency.management.user.AppUser;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;


@Entity
@Table(name = "assignment_history")
public class AssignmentHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private EmergencyCase emergency;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private RescueTeam team;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueTeam previousTeam;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private AppUser performedBy;

    @Enumerated(EnumType.STRING)
    private AssignmentAction action;

    private Instant performedAt;

    protected AssignmentHistory() {
    }

    public AssignmentHistory(EmergencyCase emergency, RescueTeam team, RescueTeam previousTeam,
                             AppUser performedBy, AssignmentAction action) {
        this.emergency = emergency;
        this.team = team;
        this.previousTeam = previousTeam;
        this.performedBy = performedBy;
        this.action = action;
        this.performedAt = Instant.now();
    }

    public Long getId() { return id; }
    public EmergencyCase getEmergency() { return emergency; }
    public RescueTeam getTeam() { return team; }
    public RescueTeam getPreviousTeam() { return previousTeam; }
    public AppUser getPerformedBy() { return performedBy; }
    public AssignmentAction getAction() { return action; }
    public Instant getPerformedAt() { return performedAt; }
}
