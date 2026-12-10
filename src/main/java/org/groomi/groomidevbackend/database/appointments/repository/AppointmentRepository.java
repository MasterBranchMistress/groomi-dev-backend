package org.groomi.groomidevbackend.database.appointments.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

}
