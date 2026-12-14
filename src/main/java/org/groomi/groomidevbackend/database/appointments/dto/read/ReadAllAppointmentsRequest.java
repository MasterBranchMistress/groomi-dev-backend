package org.groomi.groomidevbackend.database.appointments.dto.read;

import lombok.Data;

import java.util.UUID;

@Data
public class ReadAllAppointmentsRequest {
    private UUID assignedGroomerId;
    private UUID businessId;
    private String groomerToken;
}
