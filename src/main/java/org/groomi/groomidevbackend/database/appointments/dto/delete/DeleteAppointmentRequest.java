package org.groomi.groomidevbackend.database.appointments.dto.delete;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class DeleteAppointmentRequest {
    private UUID appointmentId;
    private String groomerToken;
}
