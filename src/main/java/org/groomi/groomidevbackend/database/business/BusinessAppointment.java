package org.groomi.groomidevbackend.database.business;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.groomi.groomidevbackend.database.appointments.repository.AppointmentStatus;

import java.util.UUID;

@Data
@Getter
@Setter
public class BusinessAppointment {
    UUID id;
    UUID businessId;
    UUID groomerId;
    String customerName;
    String petName;
    String service;
    String time;
    AppointmentStatus status;
}