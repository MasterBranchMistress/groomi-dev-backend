package org.groomi.groomidevbackend.database.appointments.dto.create;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class CreateAppointmentRequest {
    private UUID businessId;
    private UUID customerId;
    private UUID petId;
    private UUID assignedGroomerId;
    private List<UUID> serviceIds;
    private LocalDateTime appointmentDate;
    private LocalDateTime endDate;
    private String notes;
    private String groomerToken;
}
