package org.groomi.groomidevbackend.database.appointments.dto.read;

import org.groomi.groomidevbackend.database.appointments.repository.AppointmentStatus;
import org.groomi.groomidevbackend.database.business.repository.BusinessMembers;
import org.groomi.groomidevbackend.database.business.repository.Businesses;
import org.groomi.groomidevbackend.database.customers.repository.Customer;
import org.groomi.groomidevbackend.database.pets.repository.Pet;
import org.groomi.groomidevbackend.database.services.dto.read_service.ReadServiceResponse;


import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ReadAppointmentResponse(
        UUID id,
        Businesses business,
        UUID assignedGroomer,
        String groomerName,
        Customer customer,
        Pet pet,
        List<ReadServiceResponse> serviceIds,
        String appointmentDate,
        String endDate,
        String notes,
        String cancellationReason,
        AppointmentStatus appointmentStatus
) {}
