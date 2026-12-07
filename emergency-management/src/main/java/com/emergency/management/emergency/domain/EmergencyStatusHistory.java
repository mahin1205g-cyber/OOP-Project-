/**
 * CLASS: EmergencyStatusHistory
 * PURPOSE: Persists one lifecycle transition, its actor, optional reason, and actual timestamp.
 * OOP CONCEPTS: Encapsulation keeps event fields private; associations link the emergency and authenticated actor.
 * INTERACTION: Emergency services create this record in the same transaction as a status change.
 * WHY IT EXISTS: Citizens and admins need an auditable timeline based on persisted events, not UI guesses.
 * বাংলা: জরুরি অবস্থার প্রতিটি পরিবর্তন, actor ও সময় database-এ রাখে।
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
import jakarta.persistence.Index;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "emergency_status_history", indexes = @Index(name = "idx_status_history_emergency_time", columnList = "emergency_id, changed_at"))
public class EmergencyStatusHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private EmergencyCase emergency;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 24)
    private EmergencyStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private EmergencyStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private AppUser changedBy;

    @Column(length = 1000)
    private String note;

    @Column(nullable = false, updatable = false)
    private Instant changedAt;

    protected EmergencyStatusHistory() { }

    public EmergencyStatusHistory(EmergencyCase emergency, EmergencyStatus previousStatus,
                                  EmergencyStatus status, AppUser changedBy, String note) {
        this.emergency = emergency;
        this.previousStatus = previousStatus;
        this.status = status;
        this.changedBy = changedBy;
        this.note = note;
        this.changedAt = Instant.now();
    }

    public Long getId() { return id; }
    public EmergencyCase getEmergency() { return emergency; }
    public EmergencyStatus getPreviousStatus() { return previousStatus; }
    public EmergencyStatus getStatus() { return status; }
    public AppUser getChangedBy() { return changedBy; }
    public String getNote() { return note; }
    public Instant getChangedAt() { return changedAt; }
}
