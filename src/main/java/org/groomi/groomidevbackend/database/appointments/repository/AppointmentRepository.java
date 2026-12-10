package org.groomi.groomidevbackend.database.appointments.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.UUID;

public interface AppointmentRepository
        extends JpaRepository<Appointment, UUID> {

    boolean existsByAssignedGroomer_IdAndIdNotAndAppointmentDateLessThanAndEndDateGreaterThanAndStatusNotIn(
            UUID groomerId,
            UUID appointmentId,
            LocalDateTime newEndDate,
            LocalDateTime newStartDate,
            Collection<AppointmentStatus> excludedStatuses
    );
}
