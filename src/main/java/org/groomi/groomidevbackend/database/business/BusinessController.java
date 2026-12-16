package org.groomi.groomidevbackend.database.business;

import jakarta.validation.Valid;
import org.groomi.groomidevbackend.database.business.dto.read.ReadBusinessMembersRequest;
import org.groomi.groomidevbackend.database.business.dto.read.ReadBusinessMembersResponse;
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
}


