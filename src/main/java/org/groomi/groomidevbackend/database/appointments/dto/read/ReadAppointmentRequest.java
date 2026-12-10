package org.groomi.groomidevbackend.database.appointments.dto.read;

import lombok.Data;

import java.util.UUID;

@Data
public class ReadAppointmentRequest {
    private UUID appointmentId;
    private String groomerToken;
}
