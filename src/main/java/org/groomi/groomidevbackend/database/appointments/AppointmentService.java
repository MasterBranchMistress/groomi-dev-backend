package org.groomi.groomidevbackend.database.appointments;

import jakarta.transaction.Transactional;
import org.groomi.groomidevbackend.auth.token_generator.JwtService;
import org.groomi.groomidevbackend.dashboard.UserDashboardRepository;
import org.groomi.groomidevbackend.database.appointments.dto.create.CreateAppointmentRequest;
import org.groomi.groomidevbackend.database.appointments.dto.create.CreateAppointmentResponse;
import org.groomi.groomidevbackend.database.appointments.dto.delete.DeleteAppointmentRequest;
import org.groomi.groomidevbackend.database.appointments.dto.delete.DeleteAppointmentResponse;
import org.groomi.groomidevbackend.database.appointments.dto.read.*;
import org.groomi.groomidevbackend.database.appointments.dto.update.UpdateAppointmentRequest;
import org.groomi.groomidevbackend.database.appointments.dto.update.UpdateAppointmentResponse;
import org.groomi.groomidevbackend.database.appointments.helpers.DateFormatters;
import org.groomi.groomidevbackend.database.appointments.repository.Appointment;
import org.groomi.groomidevbackend.database.appointments.repository.AppointmentRepository;
import org.groomi.groomidevbackend.database.appointments.repository.AppointmentServiceSnapshot;
import org.groomi.groomidevbackend.database.appointments.repository.AppointmentStatus;
import org.groomi.groomidevbackend.database.business.repository.*;
import org.groomi.groomidevbackend.database.customers.repository.Customer;
import org.groomi.groomidevbackend.database.customers.repository.CustomerRepository;
import org.groomi.groomidevbackend.database.pets.repository.Pet;
import org.groomi.groomidevbackend.database.pets.repository.PetRepository;
import org.groomi.groomidevbackend.database.services.dto.read_service.ReadServiceResponse;
import org.groomi.groomidevbackend.database.services.repository.GroomingService;
import org.groomi.groomidevbackend.database.services.repository.ServiceRepository;
import org.groomi.groomidevbackend.notifications.NotificationService;
import org.groomi.groomidevbackend.notifications.dto.create.CreateNotificationRequest;
import org.groomi.groomidevbackend.notifications.enums.NotificationType;
import org.groomi.groomidevbackend.notifications.enums.ReferenceType;
import org.groomi.groomidevbackend.notifications.repository.NotificationRepository;
import org.groomi.groomidevbackend.notifications.repository.Notifications;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AppointmentService {
    private final DateFormatters dateFormatters;
    private final AppointmentRepository appointmentRepository;
    private final BusinessesRepository businessesRepository;
    private final BusinessMembersRepository businessMembersRepository;
    private final BusinessGroupsRepository businessGroupsRepository;
    private final CustomerRepository customerRepository;
    private final PetRepository petRepository;
    private final ServiceRepository serviceRepository;
    private final UserDashboardRepository userDashboardRepository;
    private final NotificationService notificationService;
    private final JwtService jwtService;

    public AppointmentService(
            DateFormatters dateFormatters,
            AppointmentRepository appointmentRepository,
            BusinessMembersRepository businessMembersRepository,
            BusinessGroupsRepository businessGroupsRepository,
            BusinessesRepository businessesRepository,
            CustomerRepository customerRepository,
            PetRepository petRepository,
            ServiceRepository serviceRepository,
            UserDashboardRepository userDashboardRepository,
            NotificationService notificationService,
            JwtService jwtService
    ) {
        this.appointmentRepository = appointmentRepository;
        this.businessMembersRepository = businessMembersRepository;
        this.businessGroupsRepository = businessGroupsRepository;
        this.businessesRepository = businessesRepository;
        this.customerRepository = customerRepository;
        this.petRepository = petRepository;
        this.serviceRepository = serviceRepository;
        this.userDashboardRepository = userDashboardRepository;
        this.dateFormatters = dateFormatters;
        this.notificationService = notificationService;
        this.jwtService = jwtService;
    }

    public ReadAllAppointmentsResponse readAllAppointments(
            ReadAllAppointmentsRequest request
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

        var business = businessesRepository
                .findByIdAndBusinessGroupId(
                        request.getBusinessId(),
                        businessGroup.getId()
                )
                .orElseThrow(() ->
                        new RuntimeException("Business not found.")
                );
        var userCanSeeNullAppointments = membership.getUserType().equals(UserType.MANAGER)
                || membership.getUserType().equals(UserType.OWNER);

        var appointments = !userCanSeeNullAppointments
                ? appointmentRepository.findAllByBusinessIdAndAssignedGroomerId(
                business.getId(),
                groomerId
        )
                : appointmentRepository.findAllByBusinessId(
                business.getId()
        );
        return new ReadAllAppointmentsResponse(
                appointments.stream()
                        .map(appointment -> {
                            var groomer = appointment.getAssignedGroomer();
                            return new ReadAppointmentResponse(
                                    appointment.getId(),
                                    appointment.getBusiness(),
                                    groomer != null ? groomer.getUserId() : null,
                                    groomer != null ? groomer.getEmail() : "Unassigned",
                                    appointment.getCustomer(),
                                    appointment.getPet(),

                                    appointment.getServices().stream()
                                            .map(service -> new ReadServiceResponse(
                                                    service.getService().getId(),
                                                    service.getService().getName(),
                                                    service.getService().getDescription(),
                                                    service.getPrice(),
                                                    service.getDurationMinutes(),
                                                    service.getService().isActive(),
                                                    service.getAppointment().getCreatedAt(),
                                                    service.getAppointment().getUpdatedAt()
                                            ))
                                            .toList(),

                                    appointment.getAppointmentDate(),
                                    appointment.getEndDate(),
                                    appointment.getNotes(),
                                    appointment.getCancellationReason(),
                                    appointment.getStatus()
                            );
                        })
                        .toList()
        );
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
        var appointment = appointmentRepository.findById(request.getAppointmentId());
        var response = appointment.orElseThrow();
        var assignedGroomer = response.getAssignedGroomer();
        var appointmentBusinessGroupId = response.getBusiness().getBusinessGroupId();
        if (!appointmentBusinessGroupId.equals(businessGroup.getId())) {
            throw new RuntimeException("This groomer does not belong to the appropriate business group.");
        }
        return new ReadAppointmentResponse(
                response.getId(),
                response.getBusiness(),
                assignedGroomer != null ? assignedGroomer.getUserId() : null,
                assignedGroomer != null ? assignedGroomer.getEmail() : null,
                response.getCustomer(),
                response.getPet(),
                response.getServices()
                        .stream()
                        .map(appointmentService -> {
                            var service = appointmentService.getService();
                            return new ReadServiceResponse(
                                    service.getId(),
                                    service.getName(),
                                    service.getDescription(),
                                    service.getPrice(),
                                    service.getDurationMinutes(),
                                    service.isActive(),
                                    service.getCreatedAt(),
                                    service.getUpdatedAt()
                            );
                        })
                        .toList(),
                response.getAppointmentDate(),
                response.getEndDate(),
                response.getNotes(),
                response.getCancellationReason(),
                response.getStatus()
        );
    }

    @Transactional
    public DeleteAppointmentResponse deleteAppointment(
            DeleteAppointmentRequest request
    ) {
        var groomerId = jwtService.extractUserId(
                request.getGroomerToken()
        );

        var membership = businessMembersRepository
                .findByUserId(groomerId)
                .orElseThrow(() ->
                        new RuntimeException("Business membership not found.")
                );
        var userType = membership.getUserType();
        if (userType.equals(UserType.EMPLOYEE)) {
            throw new RuntimeException("Employees cannot delete appointments.");
        }
        var businessGroup = businessGroupsRepository
                .findById(membership.getBusinessGroupId())
                .orElseThrow(() ->
                        new RuntimeException("Business group not found.")
                );

        var appointment = appointmentRepository
                .findById(request.getAppointmentId())
                .orElseThrow(() ->
                        new RuntimeException("Appointment not found.")
                );

        var appointmentBusinessGroupId =
                appointment.getBusiness().getBusinessGroupId();

        if (!appointmentBusinessGroupId.equals(businessGroup.getId())) {
            throw new RuntimeException(
                    "This groomer does not belong to the appropriate business group."
            );
        }

        appointmentRepository.delete(appointment);

        return new DeleteAppointmentResponse(
                "Appointment Deleted Successfully."
        );
    }

    @Transactional
    public UpdateAppointmentResponse updateAppointment(
            UpdateAppointmentRequest request
    ) {
        var groomerId = jwtService.extractUserId(
                request.getGroomerToken()
        );

        var membership = businessMembersRepository
                .findByUserId(groomerId)
                .orElseThrow(() ->
                        new RuntimeException("Business membership not found.")
                );
        var editor = userDashboardRepository.findById(membership.getUserId()).orElseThrow();

        var businessGroup = businessGroupsRepository
                .findById(membership.getBusinessGroupId())
                .orElseThrow(() ->
                        new RuntimeException("Business group not found.")
                );

        var appointment = appointmentRepository
                .findById(request.getAppointmentId())
                .orElseThrow(() ->
                        new RuntimeException("Appointment not found.")
                );

        if (!appointment.getBusiness().getBusinessGroupId()
                .equals(businessGroup.getId())) {
            throw new RuntimeException(
                    "This groomer does not belong to the appropriate business group."
            );
        }
        if (request.getAppointmentDate() == null ||
                request.getEndDate() == null ||
                !LocalDateTime.parse(request.getAppointmentDate()).isBefore(LocalDateTime.parse(request.getEndDate()))) {
            throw new RuntimeException("Invalid appointment date range.");
        }

        var customer = customerRepository
                .findById(request.getCustomerId())
                .orElseThrow(() ->
                        new RuntimeException("Customer not found.")
                );

        var pet = petRepository
                .findById(request.getPetId())
                .orElseThrow(() ->
                        new RuntimeException("Pet not found.")
                );

        if (!pet.getCustomerId().equals(customer.getId())) {
            throw new RuntimeException(
                    "This pet does not belong to the selected customer."
            );
        }

        var selectedServices = serviceRepository
                .findAllByBusinessId(appointment.getBusiness().getId());

        var requestedServiceIds = request.getServiceIds();

        var serviceMap = selectedServices.stream()
                .collect(Collectors.toMap(
                        GroomingService::getId,
                        service -> service
                ));

        if (requestedServiceIds == null ||
                requestedServiceIds.isEmpty()) {
            throw new RuntimeException(
                    "At least one service must be selected."
            );
        }

        if (requestedServiceIds.stream().distinct().count()
                != requestedServiceIds.size()) {
            throw new RuntimeException(
                    "Duplicate services are not allowed."
            );
        }

        if (!serviceMap.keySet().containsAll(requestedServiceIds)) {
            throw new RuntimeException(
                    "One or more services do not belong to this business."
            );
        }

        BusinessMembers assignedGroomer = null;
        var previousAssignedGroomer = appointment.getAssignedGroomer().getUserId();

        if (request.getAssignedGroomerId() != null) {
            assignedGroomer = businessMembersRepository
                    .findByUserId(request.getAssignedGroomerId())
                    .orElseThrow(() ->
                            new RuntimeException("Assigned groomer not found.")
                    );

            if (!assignedGroomer.getBusinessGroupId()
                    .equals(businessGroup.getId())) {
                throw new RuntimeException(
                        "Assigned groomer does not belong to this business group."
                );
            }
        }

        appointment.setCustomer(customer);
        appointment.setPet(pet);
        appointment.setAssignedGroomer(assignedGroomer);
        appointment.setNotes(request.getNotes());
        appointment.setCancellationReason(
                request.getCancellationReason()
        );
        appointment.setStatus(request.getAppointmentStatus());

        appointment.getServices().clear();

        requestedServiceIds.forEach(serviceId -> {
            var service = serviceMap.get(serviceId);

            var snapshot = new AppointmentServiceSnapshot();
            snapshot.setAppointment(appointment);
            snapshot.setService(service);
            snapshot.setPrice(service.getPrice());
            snapshot.setDurationMinutes(service.getDurationMinutes());

            appointment.getServices().add(snapshot);
        });

        if (assignedGroomer != null) {
            boolean hasConflict =
                    appointmentRepository
                            .existsByAssignedGroomer_IdAndIdNotAndAppointmentStartLessThanAndAppointmentEndGreaterThanAndStatusNotIn(
                                    assignedGroomer.getId(),
                                    appointment.getId(),
                                    LocalDateTime.parse(request.getEndDate()),
                                    LocalDateTime.parse(request.getAppointmentDate()),
                                    List.of(
                                            AppointmentStatus.CANCELLED,
                                            AppointmentStatus.NO_SHOW
                                    )
                            );

            if (hasConflict) {
                System.out.println("CONFLICT!");
                throw new RuntimeException(
                        "Groomer is already booked for this time."
                );
            }
        }
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setEndDate(request.getEndDate());
        appointment.setAppointmentStart(LocalDateTime.parse(request.getAppointmentDate()));
        appointment.setAppointmentEnd(LocalDateTime.parse(request.getEndDate()));
        appointmentRepository.save(appointment);

        UUID newGroomerId = assignedGroomer != null ? assignedGroomer.getUserId() : null;
        if (!Objects.equals(newGroomerId, previousAssignedGroomer)) {
            if (newGroomerId != null) {
                notificationService.createNotification(newGroomerId, membership.getBusinessId(), appointment.getId(), "Appointment Added by " + editor.getFirstName() + " " + editor.getLastName(), "Appointment w/ " + appointment.getPet().getName() + " on " + appointment.getAppointmentStart().toLocalDate() + " @ " + appointment.getAppointmentStart().toLocalTime(), NotificationType.NEW_ASSIGNMENT, ReferenceType.APPOINTMENT);
            }
            if (previousAssignedGroomer != null) {
                notificationService.createNotification(previousAssignedGroomer, membership.getBusinessId(), appointment.getId(), "Appointment Removed by " + editor.getFirstName() + " " + editor.getLastName(), "Appointment w/ " + appointment.getPet().getName() + " on " + appointment.getAppointmentStart().toLocalDate() + " @ " + appointment.getAppointmentStart().toLocalTime(), NotificationType.CANCEL_APPOINTMENT, ReferenceType.APPOINTMENT);
            }
        }
        return new UpdateAppointmentResponse(
                "Appointment Updated Successfully."
        );
    }

    @Transactional
    public CreateAppointmentResponse createAppointment(
            CreateAppointmentRequest request
    ) {
        var groomerId = jwtService.extractUserId(
                request.getGroomerToken()
        );
        var membership = businessMembersRepository
                .findByUserId(groomerId)
                .orElseThrow(() ->
                        new RuntimeException("Business membership not found.")
                );
        var targetMembership = businessMembersRepository.findByUserId(request.getAssignedGroomerId()).orElseThrow();
        var businessGroup = businessGroupsRepository
                .findById(membership.getBusinessGroupId())
                .orElseThrow(() ->
                        new RuntimeException("Business group not found.")
                );
        Optional<Businesses> business = businessesRepository.findById(request.getBusinessId());
        Optional<Customer> customer = customerRepository.findById(request.getCustomerId());
        Optional<Pet> pet = petRepository.findById(request.getPetId());

        var appointment = new Appointment();
        appointment.setBusiness(business.orElseThrow());
        appointment.setCustomer(customer.orElseThrow());
        appointment.setPet(pet.orElseThrow());
        appointment.setAssignedGroomer(membership);
        appointment.setNotes(request.getNotes());
        appointment.setStatus(AppointmentStatus.PENDING);
        appointment.setServices(
                request.getServiceIds().stream()
                        .map(serviceId -> {
                            var service = serviceRepository.findById(serviceId)
                                    .orElseThrow(() ->
                                            new RuntimeException("Service not found.")
                                    );

                            var appointmentService = new AppointmentServiceSnapshot();
                            appointmentService.setAppointment(appointment);
                            appointmentService.setService(service);
                            appointmentService.setPrice(service.getPrice());
                            appointmentService.setDurationMinutes(service.getDurationMinutes());
                            return appointmentService;
                        })
                        .toList()
        );

        if (!targetMembership.getId().toString().isBlank()) {
            boolean hasConflict =
                    appointmentRepository
                            .existsByAssignedGroomer_IdAndAppointmentStartLessThanAndAppointmentEndGreaterThanAndStatusNotIn(
                                    targetMembership.getId(),
                                    LocalDateTime.parse(request.getEndDate()),
                                    LocalDateTime.parse(request.getAppointmentDate()),
                                    List.of(
                                            AppointmentStatus.CANCELLED,
                                            AppointmentStatus.NO_SHOW
                                    )
                            );

            if (hasConflict) {
                System.out.println("CONFLICT!");
                throw new RuntimeException(
                        "Groomer is already booked for this time."
                );
            }
        }

        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setEndDate(request.getEndDate());
        appointment.setAppointmentStart(LocalDateTime.parse(request.getAppointmentDate()));
        appointment.setAppointmentEnd(LocalDateTime.parse(request.getEndDate()));
        appointmentRepository.save(appointment);
        notificationService.createNotification(
                membership.getUserId(),
                membership.getBusinessId(),
                appointment.getId(),
                "New Appointment Request",
                "Requested By: " + customer.get().getFirstName() + " " + customer.get().getLastName()
                        + " w/ " + appointment.getPet().getName()
                        + " on " + appointment.getAppointmentStart().toLocalDate().toString()
                        + " @ " + appointment.getAppointmentStart().toLocalTime().toString(),
                NotificationType.NEW_APPOINTMENT,
                ReferenceType.APPOINTMENT
        );
        return new CreateAppointmentResponse("Appointment Saved Successfully.");
    }

    public ReadEmployeeAppointmentsResponse readEmployeeAppointments(
            ReadEmployeeAppointmentsRequest request
    ) {
        // Get the requesting user's ID
        var groomerId = jwtService.extractUserId(
                request.getGroomerToken()
        );

        // Get requesting user's business membership
        var membership = businessMembersRepository
                .findByUserId(groomerId)
                .orElseThrow(() ->
                        new RuntimeException("Business membership not found.")
                );

        // Get the target employee's membership
        var targetMembership = businessMembersRepository
                .findByUserId(request.getEmployeeId())
                .orElseThrow(() ->
                        new RuntimeException("Target business membership not found. " + request.getEmployeeId())
                );

        System.out.println("Membership: " + targetMembership.getEmail());

        // Verify both users belong to the same business group
        if (!membership.getBusinessGroupId().equals(
                targetMembership.getBusinessGroupId()
        )) {
            throw new RuntimeException("Business membership does not match.");
        }

        // Get employee details
        var groomer = userDashboardRepository
                .findById(targetMembership.getUserId())
                .orElseThrow(() ->
                        new RuntimeException("Employee account not found.")
                );

        // Retrieve appointments assigned to this employee
        var appointments = appointmentRepository
                .findAllByAssignedGroomer_Id(
                        targetMembership.getId()
                ).stream().sorted(Comparator.comparing(Appointment::getAppointmentDate)).map(appointment ->
                        new ReadAppointmentResponse(
                                appointment.getId(),
                                appointment.getBusiness(),
                                appointment.getAssignedGroomer() != null
                                        ? appointment.getAssignedGroomer().getUserId()
                                        : null,
                                groomer.getFirstName() + " " + groomer.getLastName(),
                                appointment.getCustomer(),
                                appointment.getPet(),
                                appointment.getServices().stream()
                                        .map(service ->
                                                new ReadServiceResponse(
                                                        service.getId(),
                                                        service.getService().getName(),
                                                        service.getService().getDescription(),
                                                        service.getPrice(),
                                                        service.getDurationMinutes(),
                                                        service.getService().isActive(),
                                                        service.getService().getCreatedAt(),
                                                        service.getAppointment().getUpdatedAt()
                                                )
                                        )
                                        .toList(),
                                appointment.getAppointmentDate(),
                                appointment.getEndDate(),
                                appointment.getNotes(),
                                appointment.getCancellationReason(),
                                appointment.getStatus()
                        )
                )
                .toList();
        System.out.println(appointments);
        return new ReadEmployeeAppointmentsResponse(appointments);
    }

}