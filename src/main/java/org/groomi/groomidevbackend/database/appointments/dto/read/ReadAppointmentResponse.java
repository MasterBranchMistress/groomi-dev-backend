package org.groomi.groomidevbackend.database.appointments.dto.read;

import org.groomi.groomidevbackend.database.appointments.repository.AppointmentStatus;
import org.groomi.groomidevbackend.database.business.repository.Businesses;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ReadAppointmentResponse(
        UUID id,
        Businesses business,
        UUID assignedGroomer,
        UUID customerId,
        UUID petId,
        List<org.groomi.groomidevbackend.database.services.dto.read_service.ReadServiceResponse> serviceIds,
        LocalDateTime appointmentDate,
        LocalDateTime endDate,
        String notes,
        String cancellationReason,
        AppointmentStatus appointmentStatus
) {}

//@Id
//@GeneratedValue(strategy = GenerationType.UUID)
//private UUID id;
//
//@ManyToOne(fetch = FetchType.LAZY)
//@JoinColumn(name = "business_id", nullable = false)
//private Businesses business;
//
//@ManyToOne(fetch = FetchType.LAZY)
//@JoinColumn(name = "assigned_groomer_id")
//private BusinessMembers assignedGroomer;
//
//@ManyToOne(fetch = FetchType.LAZY)
//@JoinColumn(name = "customer_id", nullable = false)
//private Customer customer;
//
//@ManyToOne(fetch = FetchType.LAZY)
//@JoinColumn(name = "pet_id", nullable = false)
//private Pet pet;
//
//@OneToMany(
//        mappedBy = "appointment",
//        cascade = CascadeType.ALL,
//        orphanRemoval = true
//)
//private List<AppointmentService> services = new ArrayList<>();
//
//@Column(name = "appointment_date", nullable = false)
//private LocalDateTime appointmentDate;
//
//@Column(name = "end_date", nullable = false)
//private LocalDateTime endDate;
//
//@Column(name = "notes", columnDefinition = "TEXT")
//private String notes;
//
//@Column(name = "cancellation_reason", columnDefinition = "TEXT")
//private String cancellationReason;
//
//@Enumerated(EnumType.STRING)
//@Column(name = "appointment_status", nullable = false)
//private AppointmentStatus status;
//
//@CreationTimestamp
//@Column(name = "created_at", nullable = false, updatable = false)
//private LocalDateTime createdAt;
//
//@UpdateTimestamp
//@Column(name = "updated_at", nullable = false)
//private LocalDateTime updatedAt;
