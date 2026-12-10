package org.groomi.groomidevbackend.database.appointments.dto.read;

import org.groomi.groomidevbackend.database.appointments.repository.AppointmentStatus;
import org.groomi.groomidevbackend.database.business.repository.Businesses;
import org.groomi.groomidevbackend.database.services.dto.read_service.ReadServiceResponse;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ReadAppointmentResponse(
        UUID id,
        Businesses business,
        UUID assignedGroomer,
        UUID customerId,
        UUID petId,
        List<ReadServiceResponse> serviceIds,
        LocalDateTime appointmentDate,
        LocalDateTime endDate,
        String notes,
        String cancellationReason,
        AppointmentStatus appointmentStatus
) {}
