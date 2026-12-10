package org.groomi.groomidevbackend.database.appointments;

import org.groomi.groomidevbackend.auth.token_generator.JwtService;
import org.groomi.groomidevbackend.database.appointments.dto.read.ReadAppointmentRequest;
import org.groomi.groomidevbackend.database.appointments.dto.read.ReadAppointmentResponse;
import org.groomi.groomidevbackend.database.appointments.repository.AppointmentRepository;
import org.groomi.groomidevbackend.database.business.repository.BusinessGroupsRepository;
import org.groomi.groomidevbackend.database.business.repository.BusinessMembersRepository;
import org.groomi.groomidevbackend.database.services.dto.read_service.ReadServiceResponse;
import org.springframework.stereotype.Service;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final BusinessMembersRepository businessMembersRepository;
    private final BusinessGroupsRepository businessGroupsRepository;
    private final JwtService jwtService;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            BusinessMembersRepository businessMembersRepository,
            BusinessGroupsRepository businessGroupsRepository,
            JwtService jwtService
    ) {
        this.appointmentRepository = appointmentRepository;
        this.businessMembersRepository = businessMembersRepository;
        this.businessGroupsRepository = businessGroupsRepository;
        this.jwtService = jwtService;
    }

    public ReadAppointmentResponse readAppointment(
            ReadAppointmentRequest request
    ) {
        var groomerId = jwtService.extractUserId(
                request.getGroomerToken()
        );
        var membership = businessMembersRepository
                .findByUserId(groomerId)
                .orElseThrow(() ->
                        new RuntimeException("Business membership not found.")
                );
        var businessGroup = businessGroupsRepository
                .findById(membership.getBusinessGroupId())
                .orElseThrow(() ->
                        new RuntimeException("Business group not found.")
                );
        var appointment =  appointmentRepository.findById(request.getAppointmentId());
        var response =  appointment.orElseThrow();
        var appointmentBusinessGroupId = response.getBusiness().getBusinessGroupId();
        if(!appointmentBusinessGroupId.equals(businessGroup.getId())){
            throw new RuntimeException("This groomer does not belong to the appropriate business group.");
        }
        return new ReadAppointmentResponse(
                response.getId(),
                response.getBusiness(),
                response.getAssignedGroomer().getId(),
                response.getCustomer().getId(),
                response.getPet().getId(),
                response.getServices()
                        .stream()
                        .map(service -> new ReadServiceResponse(
                                service.serviceId(),
                                service.name(),
                                service.description(),
                                service.price(),
                                service.duration(),
                                service.isActive(),
                                service.createdAt(),
                                service.updatedAt()
                                ))
                                .toList(),
                response.getAppointmentDate(),
                response.getEndDate(),
                response.getNotes(),
                response.getCancellationReason(),
                response.getStatus()
                );
            }
        }


