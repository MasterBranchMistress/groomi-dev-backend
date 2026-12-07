package org.groomi.groomidevbackend.database.services;

import jakarta.validation.Valid;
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
import org.groomi.groomidevbackend.shared_packages.api_response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/services")
public class ServiceController {

    private final ServiceService serviceService;

    public ServiceController(ServiceService serviceService) {
        this.serviceService = serviceService;
    }

    @PostMapping("/create-service")
    public ResponseEntity<ApiResponse<
        CreateServiceResponse >> createService(
            @Valid @RequestBody
            CreateServiceRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Created service successfully",
                        serviceService.createService(request)
                ));
    }
    @PostMapping("/read-service")
    public ResponseEntity<ApiResponse<
            ReadServiceResponse>> readService(
            @Valid @RequestBody
            ReadServiceRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Retrieved service successfully",
                        serviceService.readService(request)
                ));
    }

    @PostMapping("/read-services")
    public ResponseEntity<ApiResponse<
            ReadAllServicesResponse>> readService(
            @Valid @RequestBody
            ReadAllServicesRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Retrieved all services successfully",
                        serviceService.readServices(request)
                ));
    }
    @PostMapping("/delete-service")
    public ResponseEntity<ApiResponse<
            DeleteServiceResponse>> deleteService(
            @Valid @RequestBody
            DeleteServiceRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Retrieved all services successfully",
                        serviceService.deleteService(request)
                ));
    }

    @PostMapping("/update-service")
    public ResponseEntity<ApiResponse<
            UpdateServiceResponse>> deleteService(
            @Valid @RequestBody
            UpdateServiceRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Retrieved all services successfully",
                        serviceService.updateService(request)
                ));
    }
}

