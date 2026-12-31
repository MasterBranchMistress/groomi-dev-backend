package org.groomi.groomidevbackend.database.appointments.repository;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.groomi.groomidevbackend.database.business.repository.BusinessMembers;
import org.groomi.groomidevbackend.database.business.repository.Businesses;
import org.groomi.groomidevbackend.database.customers.repository.Customer;
import org.groomi.groomidevbackend.database.pets.repository.Pet;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = false)
    private Businesses business;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_groomer_id")
    private BusinessMembers assignedGroomer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    @OneToMany(
            mappedBy = "appointment",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<AppointmentServiceSnapshot> services = new ArrayList<>();

    @Column(name = "appointment_date")
    private String appointmentDate;

    @Column(name = "end_date")
    private String endDate;

    @Column(name = "appointment_start")
    private LocalDateTime appointmentStart;

    @Column(name = "appointment_end")
    private LocalDateTime appointmentEnd;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "cancellation_reason", columnDefinition = "TEXT")
    private String cancellationReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "appointment_status", nullable = false)
    private AppointmentStatus status;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}