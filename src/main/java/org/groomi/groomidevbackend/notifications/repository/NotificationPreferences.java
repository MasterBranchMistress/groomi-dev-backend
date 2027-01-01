package org.groomi.groomidevbackend.notifications.repository;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "notification_preferences")
public class NotificationPreferences {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(name = "appointments", nullable = false)
    private boolean appointments = true;

    @Column(name = "messages", nullable = false)
    private boolean messages = true;

    @Column(name = "customer_updates", nullable = false)
    private boolean customerUpdates = true;

    @Column(name = "team_updates", nullable = false)
    private boolean teamUpdates = true;

    @Column(name = "business_updates", nullable = false)
    private boolean businessUpdates = true;
}
