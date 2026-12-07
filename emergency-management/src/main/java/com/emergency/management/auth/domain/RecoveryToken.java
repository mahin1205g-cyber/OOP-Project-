/**
 * CLASS: RecoveryToken
 * PURPOSE: Stores only a hash of a short-lived, one-use username or password recovery token.
 * OOP CONCEPTS: Encapsulation protects token state; association links it to the account being verified.
 * INTERACTION: RecoveryService creates, validates, and consumes tokens sent through EmailDeliveryService.
 * WHY IT EXISTS: Recovery must verify registered contact ownership without exposing account data.
 * বাংলা: একবার ব্যবহারযোগ্য recovery token-এর hash ও মেয়াদ সংরক্ষণ করে।
 */
package com.emergency.management.auth.domain;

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
@Table(name = "recovery_tokens")
public class RecoveryToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private RecoveryPurpose purpose;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private AppUser account;

    @Column(nullable = false)
    private Instant expiresAt;

    private Instant consumedAt;

    protected RecoveryToken() {
    }

    public RecoveryToken(String tokenHash, RecoveryPurpose purpose, AppUser account, Instant expiresAt) {
        this.tokenHash = tokenHash;
        this.purpose = purpose;
        this.account = account;
        this.expiresAt = expiresAt;
    }

    public Long getId() { return id; }
    public RecoveryPurpose getPurpose() { return purpose; }
    public AppUser getAccount() { return account; }
    public Instant getExpiresAt() { return expiresAt; }
    public boolean isUsableAt(Instant now) { return consumedAt == null && now.isBefore(expiresAt); }
    public void consumeAt(Instant now) { this.consumedAt = now; }
}
