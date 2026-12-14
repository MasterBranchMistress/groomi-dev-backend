package org.groomi.groomidevbackend.database.appointments.dto.read;

import java.util.List;

public record ReadAllAppointmentsResponse(List<ReadAppointmentResponse> appointments) {
}
