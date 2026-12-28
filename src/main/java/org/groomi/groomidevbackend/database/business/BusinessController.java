package org.groomi.groomidevbackend.database.business;

import jakarta.validation.Valid;
import org.groomi.groomidevbackend.database.business.dto.create.CreateBusinessRequest;
import org.groomi.groomidevbackend.database.business.dto.create.CreateBusinessResponse;
import org.groomi.groomidevbackend.database.business.dto.delete.DeleteBusinessRequest;
import org.groomi.groomidevbackend.database.business.dto.delete.DeleteBusinessResponse;
import org.groomi.groomidevbackend.database.business.dto.read.*;
import org.groomi.groomidevbackend.database.business.dto.update.UpdateBusinessRequest;
import org.groomi.groomidevbackend.database.business.dto.update.UpdateBusinessResponse;
import org.groomi.groomidevbackend.shared_packages.api_response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/businesses")
public class BusinessController {

    private final BusinessService businessService;

    public BusinessController(BusinessService businessService) {
        this.businessService = businessService;
    }

@PostMapping("/read-business-members")
public ResponseEntity<ApiResponse<ReadBusinessMembersResponse>> readBusinessMembers(
    @Valid @RequestBody ReadBusinessMembersRequest request
) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Retrieved Business Owners",
                        businessService.readBusinessMembers(request)
));
    }

    @PostMapping("/read-all-businesses")
    public ResponseEntity<ApiResponse<ReadAllBusinessesResponse>> readAllBusinesses(
            @Valid @RequestBody ReadAllBusinessesRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Retrieved All Businesses",
                        businessService.readAllBusinesses(request)
                ));
    }

    @PostMapping("/read-business")
    public ResponseEntity<ApiResponse<ReadBusinessResponse>> readBusiness(
            @Valid @RequestBody ReadBusinessRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Retrieved Business",
                        businessService.readBusiness(request)
                ));
    }

    @PostMapping("/create-business")
    public ResponseEntity<ApiResponse<CreateBusinessResponse>> createBusiness(
            @Valid @RequestBody CreateBusinessRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        "Created Business Successfully.",
                        businessService.createBusiness(request)
                ));
    }

    @PostMapping("/update-business")
    public ResponseEntity<ApiResponse<UpdateBusinessResponse>> updateBusiness(
            @Valid @RequestBody UpdateBusinessRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Updated Business",
                        businessService.updateBusiness(request)
                ));
    }

    @PostMapping("/delete-business")
    public ResponseEntity<ApiResponse<DeleteBusinessResponse>> deleteBusiness(
            @Valid @RequestBody DeleteBusinessRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Deleted Business",
                        businessService.deleteBusiness(request)
                ));
    }
}


