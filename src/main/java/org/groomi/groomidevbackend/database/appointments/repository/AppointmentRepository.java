package org.groomi.groomidevbackend.database.appointments.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface AppointmentRepository
        extends JpaRepository<Appointment, UUID> {

    @Modifying
    @Query(""" 
            UPDATE Appointment a SET a.assignedGroomer = NULL WHERE a.assignedGroomer.id = :groomerId 
            """
    )
    void unassignGroomerFromAppointments(@Param("groomerId") UUID groomerId);

    boolean existsByAssignedGroomer_IdAndIdNotAndAppointmentDateLessThanAndEndDateGreaterThanAndStatusNotIn(
            UUID groomerId,
            UUID appointmentId,
            LocalDateTime newEndDate,
            LocalDateTime newStartDate,
            Collection<AppointmentStatus> excludedStatuses
    );

    List<Appointment> findAllByBusinessId(
            UUID businessId
    );

    List<Appointment> findAllByBusinessIdAndAssignedGroomerId(UUID businessId, UUID groomerId);

    List<Appointment> findAllByAssignedGroomer_Id(UUID assignedGroomerId);
}
