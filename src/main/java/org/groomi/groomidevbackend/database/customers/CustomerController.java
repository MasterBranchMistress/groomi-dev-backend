package org.groomi.groomidevbackend.database.customers;



import jakarta.validation.Valid;

import org.groomi.groomidevbackend.database.customers.dto.create_customer.CreateCustomerRequest;
import org.groomi.groomidevbackend.database.customers.dto.create_customer.CreateCustomerResponse;
import org.groomi.groomidevbackend.database.customers.dto.read_customer.GetAllCustomersRequest;
import org.groomi.groomidevbackend.database.customers.dto.read_customer.GetAllCustomersResponse;
import org.groomi.groomidevbackend.database.customers.dto.read_customer.ReadPetOwnerRequest;
import org.groomi.groomidevbackend.database.customers.dto.read_customer.ReadPetOwnerResponse;
import org.groomi.groomidevbackend.database.customers.dto.update_customer.UpdatePetOwnerRequest;
import org.groomi.groomidevbackend.database.customers.dto.update_customer.UpdatePetOwnerResponse;
import org.groomi.groomidevbackend.metadata.customers.dto.delete_pet_owner.DeletePetOwnerRequest;
import org.groomi.groomidevbackend.metadata.customers.dto.delete_pet_owner.DeletePetOwnerResponse;

import org.groomi.groomidevbackend.shared_packages.api_response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customer")
public class CustomerController {

    private final CustomerService CustomerService;

    public CustomerController(CustomerService CustomerService) {
        this.CustomerService = CustomerService;
    }
    @PostMapping("/all-customers")
    public ResponseEntity<ApiResponse<GetAllCustomersResponse>> readAllCustomers(
            @Valid @RequestBody GetAllCustomersRequest request
            ){
        return  ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(
                "All customers retrieved",
                CustomerService.getCustomerList(request)
        ));
    }

    @PostMapping("/read-customer")
    public ResponseEntity<ApiResponse<ReadPetOwnerResponse>> readPetOwner(
            @Valid @RequestBody ReadPetOwnerRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Successfully retrieved owner.",
                        CustomerService.readPetOwner(request)
                ));
    }

    @PostMapping("/create-customer")
    public ResponseEntity<ApiResponse<CreateCustomerResponse>> createPetOwner(
            @Valid @RequestBody CreateCustomerRequest request
            ){
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(
                "Successfully created new pet owner.",
                CustomerService.createPetOwner(request)
        ));
    }

    @PostMapping("/delete-customer")
    public ResponseEntity<ApiResponse<DeletePetOwnerResponse>> deletePetOwner(
            @Valid @RequestBody DeletePetOwnerRequest request
            ){
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(
                "Successfully Deleted pet owner",
                CustomerService.deletePetOwner(request)
        ));
    }
    @PostMapping("/update-customer")
    public ResponseEntity<ApiResponse<UpdatePetOwnerResponse>> updatePetOwner(
            @Valid @RequestBody UpdatePetOwnerRequest request
            ){
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(
                "Successfully updated pet owner",
                CustomerService.updatePetOwner(request)
        ));
    }
}
