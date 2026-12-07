package org.groomi.groomidevbackend.database.services;

import org.groomi.groomidevbackend.auth.token_generator.JwtService;
import org.groomi.groomidevbackend.auth.token_generator.token_types.TokenType;
import org.groomi.groomidevbackend.database.business.repository.*;
import org.groomi.groomidevbackend.database.pets.dto.delete_pet.DeletePetRequest;
import org.groomi.groomidevbackend.database.services.dto.create_service.CreateServiceRequest;
import org.groomi.groomidevbackend.database.services.dto.create_service.CreateServiceResponse;
import org.groomi.groomidevbackend.database.services.dto.delete_service.DeleteServiceRequest;
import org.groomi.groomidevbackend.database.services.dto.delete_service.DeleteServiceResponse;
import org.groomi.groomidevbackend.database.services.dto.read_service.ReadAllServicesRequest;
import org.groomi.groomidevbackend.database.services.dto.read_service.ReadAllServicesResponse;
import org.groomi.groomidevbackend.database.services.dto.read_service.ReadServiceRequest;
import org.groomi.groomidevbackend.database.services.dto.read_service.ReadServiceResponse;
import org.groomi.groomidevbackend.database.services.dto.update_service.UpdateServiceRequest;
import org.groomi.groomidevbackend.database.services.dto.update_service.UpdateServiceResponse;
import org.groomi.groomidevbackend.database.services.repository.GroomingService;
import org.groomi.groomidevbackend.database.services.repository.ServiceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ServiceService {

    private final ServiceRepository serviceRepository;
    private final BusinessMembersRepository businessMembersRepository;
    private final BusinessesRepository businessesRepository;
    private final JwtService jwtService;

    public ServiceService(
            ServiceRepository serviceRepository,
            BusinessMembersRepository businessMembersRepository,
            BusinessGroupsRepository businessGroupsRepository,
            BusinessesRepository businessesRepository,
            JwtService jwtService
    ) {
        this.serviceRepository = serviceRepository;
        this.businessMembersRepository = businessMembersRepository;
        this.businessesRepository = businessesRepository;
        this.jwtService = jwtService;
    }

    public CreateServiceResponse createService(CreateServiceRequest request) {
        try{
            UUID groomerId = jwtService.extractUserId(request.getGroomerToken());
            var membership = businessMembersRepository.findByUserId(groomerId)
                    .orElseThrow(() -> new RuntimeException("Groomer doesn't belong to a company"));
            UUID businessGroupId = membership.getBusinessGroupId();
            var business = businessesRepository
                    .findByIdAndBusinessGroupId(request.getBusinessId(), businessGroupId)
                    .orElseThrow(() ->
                            new RuntimeException("Business not found"));
            GroomingService service = new GroomingService();
            service.setBusiness(business);
            service.setName(request.getName());
            service.setDescription(request.getDescription());
            service.setPrice(request.getPrice());
            service.setDurationMinutes(request.getDuration());
            service.setActive(request.getIsActive());
            service.setDescription(request.getDescription());
            service.setCreatedAt(LocalDateTime.now());
            service.setUpdatedAt(LocalDateTime.now());
            serviceRepository.save(service);
            return new CreateServiceResponse("Service created successfully");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public ReadServiceResponse readService(ReadServiceRequest request){
        try{
            UUID groomerId = jwtService.extractUserId(request.getGroomerToken());
            businessMembersRepository.findByUserId(groomerId)
                    .orElseThrow(() -> new RuntimeException("Groomer doesn't belong to a company"));
            var service = serviceRepository.findById(request.getServiceId());
            var response = service.orElseThrow();
            return new ReadServiceResponse(
                    response.getId(),
                    response.getName(),
                    response.getDescription(),
                    response.getPrice(),
                    response.getDurationMinutes(),
                    response.isActive(),
                    response.getCreatedAt(),
                    response.getUpdatedAt()
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public ReadAllServicesResponse readServices(ReadAllServicesRequest request){
        try{
            UUID groomerId = jwtService.extractUserId(request.getGroomerToken());
            var membership = businessMembersRepository.findByUserId(groomerId)
                    .orElseThrow(() -> new RuntimeException("Groomer doesn't belong to a company"));
            UUID businessGroupId = membership.getBusinessGroupId();
            var business = businessesRepository
                    .findByIdAndBusinessGroupId(request.getBusinessId(), businessGroupId)
                    .orElseThrow(() ->
                            new RuntimeException("Business not found"));
            var services =  serviceRepository.findAllByBusinessId(business.getId());
            var response = services.stream()
                    .map(service -> new ReadServiceResponse(
                            service.getId(),
                            service.getName(),
                            service.getDescription(),
                            service.getPrice(),
                            service.getDurationMinutes(),
                            service.isActive(),
                            service.getCreatedAt(),
                            service.getUpdatedAt()
                    ))
                    .toList();

            return new ReadAllServicesResponse(response);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public DeleteServiceResponse deleteService(DeleteServiceRequest request){
        UUID groomerId = jwtService.extractUserId(request.getGroomerToken());
        var membership = businessMembersRepository.findByUserId(groomerId)
                .orElseThrow(() -> new RuntimeException("Groomer doesn't belong to a company"));
        UserType userType =  membership.getUserType();
        if (userType.equals(UserType.EMPLOYEE)){
            return new DeleteServiceResponse("Employee is not allowed to delete services.");
        }
        var service =  serviceRepository.findById(request.getServiceId());
        var response =  service.orElseThrow();
        serviceRepository.delete(response);
        return new DeleteServiceResponse("Service successfully deleted.");
    }

    public UpdateServiceResponse updateService(UpdateServiceRequest request){
        UUID groomerId = jwtService.extractUserId(request.getGroomerToken());
        var membership = businessMembersRepository.findByUserId(groomerId)
                .orElseThrow(() -> new RuntimeException("Groomer doesn't belong to a company"));
        UserType userType =  membership.getUserType();
        if (userType.equals(UserType.EMPLOYEE)){
            return new UpdateServiceResponse(
                    "Employee cannot update services"
            );
        }
        var service =  serviceRepository.findById(request.getServiceId());
        var existingService =  service.orElseThrow();
        existingService.setName(request.getName());
        existingService.setDescription(request.getDescription());
        existingService.setPrice(request.getPrice());
        existingService.setActive(request.getIsActive());
        existingService.setUpdatedAt(LocalDateTime.now());
        existingService.setDurationMinutes(request.getDuration());
        serviceRepository.save(existingService);
        return new UpdateServiceResponse("Updated Service Successfully.");
    }
}


