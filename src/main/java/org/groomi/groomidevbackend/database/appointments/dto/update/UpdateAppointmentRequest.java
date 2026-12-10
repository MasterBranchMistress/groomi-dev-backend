package org.groomi.groomidevbackend.database.appointments.dto.update;

import lombok.Getter;
import lombok.Setter;
import org.groomi.groomidevbackend.database.appointments.repository.AppointmentStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class UpdateAppointmentRequest {
    private UUID appointmentId;
    private UUID customerId;
    private UUID petId;
    private UUID assignedGroomerId;
    private List<UUID> serviceIds;
    private LocalDateTime appointmentDate;
    private LocalDateTime endDate;
    private String notes;
    private String cancellationReason;
    private AppointmentStatus appointmentStatus;
    private String groomerToken;
}
