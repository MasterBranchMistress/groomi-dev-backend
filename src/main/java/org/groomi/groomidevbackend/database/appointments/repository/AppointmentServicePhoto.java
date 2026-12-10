package org.groomi.groomidevbackend.database.appointments.repository;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "grooming_photos")
public class AppointmentServicePhoto {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_service_id", nullable = false)
    private AppointmentServiceSnapshot appointmentServiceSnapshot;

    @Column(name = "photo_url", nullable = false, length = 1000)
    private String photoUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "photo_type", nullable = false)
    private AppointmentServicePhotoType photoType;

    @Column(name = "caption", columnDefinition = "TEXT")
    private String caption;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
