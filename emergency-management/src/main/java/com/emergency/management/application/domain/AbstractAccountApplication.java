/**
 * ABSTRACT CLASS: AbstractAccountApplication
 * PURPOSE: Holds shared, private applicant and review state for account-producing applications.
 * OOP CONCEPTS: This abstract mapped superclass shares review state through inheritance; encapsulation allows only
 * approve/reject methods to change status; reviewer and resulting account are entity associations.
 * OOP EXAMPLE: RescueTeamApplication and TeamJoinApplication inherit approve()/reject() without duplicating rules.
 * INTERACTION: RescueTeamApplication and TeamJoinApplication inherit these fields and methods.
 * WHY IT EXISTS: The three approval workflows need the same audited, one-way review rules.
 * বাংলা: account তৈরি করতে পারে এমন আবেদনগুলোর common তথ্য ও review lifecycle রাখে।
 */
package com.emergency.management.application.domain;

import com.emergency.management.user.AppUser;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import java.time.Instant;

@MappedSuperclass
public abstract class AbstractAccountApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, length = 40)
    private String username;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(name = "mobile_number", nullable = false, length = 20)
    private String mobileNumber;

    @JsonIgnore
    @Column(name = "password_hash", length = 100)
    private String passwordHash;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicant_account_id")
    private AppUser applicantAccount;

    @Column(nullable = false, length = 2000)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ApplicationStatus status = ApplicationStatus.PENDING;

    @Column(name = "submitted_at", nullable = false, updatable = false)
    private Instant submittedAt = Instant.now();

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "rejection_reason", length = 1000)
    private String rejectionReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_id")
    private AppUser reviewedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_account_id")
    private AppUser createdAccount;

    protected AbstractAccountApplication() { }

    protected AbstractAccountApplication(String fullName, String username, String email,
            String mobileNumber, String passwordHash, String reason, AppUser applicantAccount) {
        this.fullName = fullName;
        this.username = username;
        this.email = email;
        this.mobileNumber = mobileNumber;
        this.passwordHash = passwordHash;
        this.applicantAccount = applicantAccount;
        this.reason = reason;
        this.submittedAt = Instant.now();
        this.status = ApplicationStatus.PENDING;
    }

    public final void approve(AppUser reviewer, AppUser account) {
        requirePending();
        this.status = ApplicationStatus.APPROVED;
        this.reviewedBy = reviewer;
        this.createdAccount = account;
        this.reviewedAt = Instant.now();
        this.rejectionReason = null;
        this.passwordHash = null;
    }

    public final void reject(AppUser reviewer, String reason) {
        requirePending();
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("A rejection reason is required.");
        this.status = ApplicationStatus.REJECTED;
        this.reviewedBy = reviewer;
        this.reviewedAt = Instant.now();
        this.rejectionReason = reason.trim();
        this.passwordHash = null;
    }

    private void requirePending() {
        if (status != ApplicationStatus.PENDING) throw new IllegalStateException("Only pending applications can be reviewed.");
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getMobileNumber() { return mobileNumber; }
    public String getPasswordHash() { return passwordHash; }
    public String getReason() { return reason; }
    public ApplicationStatus getStatus() { return status; }
    public Instant getSubmittedAt() { return submittedAt; }
    public Instant getReviewedAt() { return reviewedAt; }
    public String getRejectionReason() { return rejectionReason; }
    public AppUser getReviewedBy() { return reviewedBy; }
    public AppUser getCreatedAccount() { return createdAccount; }
    public AppUser getApplicantAccount() { return applicantAccount; }
}
