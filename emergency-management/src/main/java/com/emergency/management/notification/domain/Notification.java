/**
 * CLASS: Notification
 * PURPOSE: Persists an in-app message addressed to one SERMS account.
 * OOP CONCEPTS: Encapsulation protects read state; a many-to-one association links the notification to its recipient,
 * while enum and scalar fields store the event details.
 * OOP EXAMPLE: markRead() changes readAt once; callers cannot directly set the private read timestamp.
 * INTERACTION: DatabaseNotificationService creates it and NotificationRepository scopes reads to the recipient.
 * WHY IT EXISTS: The system needs real persisted unread/read alerts instead of fake email or SMS messages.
 * বাংলা: নির্দিষ্ট account-এর জন্য in-app notification এবং read state সংরক্ষণ করে।
 */
package com.emergency.management.notification.domain;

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
@Table(name = "notifications", indexes = @Index(name = "idx_notifications_recipient_created", columnList = "recipient_id, created_at"))
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private AppUser recipient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private NotificationType type;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 1000)
    private String message;

    private Long emergencyId;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant readAt;

    protected Notification() { }

    public Notification(AppUser recipient, NotificationType type, String title, String message, Long emergencyId) {
        this.recipient = recipient;
        this.type = type;
        this.title = title;
        this.message = message;
        this.emergencyId = emergencyId;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public AppUser getRecipient() { return recipient; }
    public NotificationType getType() { return type; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public Long getEmergencyId() { return emergencyId; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getReadAt() { return readAt; }
    public boolean isRead() { return readAt != null; }

    public void markRead(Instant readAt) {
        if (this.readAt == null) this.readAt = readAt;
    }
}
