package org.groomi.groomidevbackend.database.appointments.dto.read;

import lombok.Data;

import java.util.UUID;

@Data
public class ReadEmployeeAppointmentsRequest {
    UUID employeeId;
    String groomerToken;
}
