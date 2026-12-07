/**
 * CLASS: EmergencyProgressUpdate
 * PURPOSE: Records an individual rescue-team progress note and resulting emergency status.
 * OOP CONCEPTS: Encapsulation keeps each progress event read-only after construction; associations connect
 * the report and authenticated staff member.
 * INTERACTION: RescueProgressService creates updates only after checking the signed-in team's assignment.
 * WHY IT EXISTS: Citizens and administrators need a durable timeline of response progress.
 * বাংলা: উদ্ধারকারী দলের অগ্রগতি ও সংশ্লিষ্ট কর্মীর সময়ভিত্তিক history রাখে।
 */
package com.emergency.management.emergency.domain;

import com.emergency.management.user.AppUser;
import jakarta.persistence.Column;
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
@Table(name = "emergency_progress_updates")
public class EmergencyProgressUpdate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private EmergencyCase emergency;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private AppUser updatedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private EmergencyStatus status;

    @Column(nullable = false, length = 1000)
    private String note;

    @Column(nullable = false, updatable = false)
    private Instant updatedAt;

    protected EmergencyProgressUpdate() {
    }

    public EmergencyProgressUpdate(EmergencyCase emergency, AppUser updatedBy,
                                   EmergencyStatus status, String note) {
        this.emergency = emergency;
        this.updatedBy = updatedBy;
        this.status = status;
        this.note = note;
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public EmergencyCase getEmergency() { return emergency; }
    public AppUser getUpdatedBy() { return updatedBy; }
    public EmergencyStatus getStatus() { return status; }
    public String getNote() { return note; }
    public Instant getUpdatedAt() { return updatedAt; }
}
