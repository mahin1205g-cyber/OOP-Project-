/**
 * CLASS: EmergencyCase
 * PURPOSE: Stores one citizen report, emergency contact, and controlled review/assignment/response state.
 * OOP CONCEPTS: Encapsulation keeps state private; domain methods enforce lifecycle changes; composition embeds an
 * AdministrativeAddress value; associations connect the report to its citizen and current rescue team.
 * OOP EXAMPLE: approve(), assign(), and updateProgress() reject transitions that are invalid for the current status.
 * INTERACTION: Report and assignment services create and update it; history entities record each change.
 * WHY IT EXISTS: The backend must validate report ownership and permit assignment only after approval.
 * বাংলা: নাগরিকের প্রতিবেদন, অবস্থা এবং বর্তমান উদ্ধারকারী দল সংরক্ষণ করে।
 */
package com.emergency.management.emergency.domain;

import com.emergency.management.rescue.domain.RescueTeam;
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
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;


@Entity
@Table(name = "emergencies", indexes = {
        @Index(name = "idx_emergencies_status_submitted", columnList = "status, submitted_at"),
        @Index(name = "idx_emergencies_assigned_team_status", columnList = "assigned_team_id, status")
})
public class EmergencyCase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 140)
    private String title;

    @Column(nullable = false, length = 4000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private EmergencyCategory category;

    @Column(name = "location", nullable = false, length = 300)
    private String location;

    @Column(name = "contact_number", nullable = false, length = 20)
    private String contactNumber;

    @Column
    private Double latitude;

    @Column
    private Double longitude;

    @jakarta.persistence.Embedded
    private AdministrativeAddress administrativeAddress;

    @Column(name = "submission_key", columnDefinition = "uuid")
    private UUID submissionKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private EmergencyStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private EmergencyPriority priority = EmergencyPriority.MEDIUM;

    @Column(length = 1000)
    private String rejectionReason;

    @Column(nullable = false, updatable = false)
    private Instant submittedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private AppUser citizen;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueTeam assignedTeam;

    @Version
    private long version;

    protected EmergencyCase() {
    }

    public EmergencyCase(String title, String description, EmergencyCategory category,
                         String location, Double latitude, Double longitude,
                         String contactNumber, AdministrativeAddress administrativeAddress,
                         UUID submissionKey, AppUser citizen) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.location = location;
        this.contactNumber = contactNumber;
        this.latitude = latitude;
        this.longitude = longitude;
        this.administrativeAddress = administrativeAddress;
        this.submissionKey = submissionKey;
        this.citizen = citizen;
        this.status = EmergencyStatus.PENDING;
        this.priority = EmergencyPriority.MEDIUM;
        this.submittedAt = Instant.now();
    }

    /** Creates a report fixture without a client retry key for existing internal and test setup code. */
    public EmergencyCase(String title, String description, EmergencyCategory category,
                         String location, Double latitude, Double longitude, AppUser citizen) {
        this(title, description, category, location, latitude, longitude,
                citizen.getMobileNumber(), null, null, citizen);
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public EmergencyCategory getCategory() { return category; }
    public String getLocation() { return location; }
    public String getContactNumber() { return contactNumber; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public AdministrativeAddress getAdministrativeAddress() { return administrativeAddress; }
    public UUID getSubmissionKey() { return submissionKey; }
    public EmergencyStatus getStatus() { return status; }
    public EmergencyPriority getPriority() { return priority; }
    public String getRejectionReason() { return rejectionReason; }
    public Instant getSubmittedAt() { return submittedAt; }
    public AppUser getCitizen() { return citizen; }
    public RescueTeam getAssignedTeam() { return assignedTeam; }

    // Domain methods are the only path for lifecycle changes; callers cannot assign status directly.
    public void approve() {
        requireStatus(EmergencyStatus.PENDING);
        this.status = EmergencyStatus.APPROVED;
        this.rejectionReason = null;
    }

    public void reject(String reason) {
        requireStatus(EmergencyStatus.PENDING);
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A rejection reason is required.");
        }
        this.rejectionReason = reason.trim();
        this.status = EmergencyStatus.REJECTED;
    }

    public void changePriority(EmergencyPriority priority) {
        if (priority == null) throw new IllegalArgumentException("Priority is required.");
        if (status == EmergencyStatus.REJECTED || status == EmergencyStatus.RESOLVED) {
            throw new IllegalStateException("Priority cannot change after an emergency is closed.");
        }
        this.priority = priority;
    }

    public void assign(RescueTeam team) {
        requireStatus(EmergencyStatus.APPROVED);
        if (team == null) throw new IllegalArgumentException("A rescue team is required.");
        this.assignedTeam = team;
        this.status = EmergencyStatus.ASSIGNED;
    }

    public void reassign(RescueTeam team) {
        requireStatus(EmergencyStatus.ASSIGNED);
        if (team == null) throw new IllegalArgumentException("A rescue team is required.");
        this.assignedTeam = team;
    }

    public void cancelAssignment() {
        requireStatus(EmergencyStatus.ASSIGNED);
        this.assignedTeam = null;
        this.status = EmergencyStatus.APPROVED;
    }

    public void acceptAssignment() {
        requireStatus(EmergencyStatus.ASSIGNED);
        this.status = EmergencyStatus.ACCEPTED;
    }

    public void updateProgress(EmergencyStatus nextStatus) {
        if (status != EmergencyStatus.ACCEPTED && status != EmergencyStatus.IN_PROGRESS) {
            throw new IllegalStateException("Only accepted emergencies can receive progress updates.");
        }
        if (nextStatus != EmergencyStatus.IN_PROGRESS && nextStatus != EmergencyStatus.RESOLVED) {
            throw new IllegalArgumentException("Rescue teams may set progress to IN_PROGRESS or RESOLVED.");
        }
        if (status == EmergencyStatus.IN_PROGRESS && nextStatus == EmergencyStatus.IN_PROGRESS) return;
        this.status = nextStatus;
    }

    private void requireStatus(EmergencyStatus... permitted) {
        for (EmergencyStatus allowed : permitted) {
            if (status == allowed) return;
        }
        throw new IllegalStateException("Emergency status does not permit this operation.");
    }
}
