package org.groomi.groomidevbackend.database.pets;

import jakarta.validation.Valid;
import org.groomi.groomidevbackend.database.pets.dto.create_pet.CreatePetRequest;
import org.groomi.groomidevbackend.database.pets.dto.create_pet.CreatePetResponse;
import org.groomi.groomidevbackend.database.pets.dto.delete_pet.DeletePetRequest;
import org.groomi.groomidevbackend.database.pets.dto.delete_pet.DeletePetResponse;
import org.groomi.groomidevbackend.database.pets.dto.read_pet.ReadPetProfileRequest;
import org.groomi.groomidevbackend.database.pets.dto.read_pet.ReadPetProfileResponse;
import org.groomi.groomidevbackend.database.pets.dto.read_pet.ReadPetsRequest;
import org.groomi.groomidevbackend.database.pets.dto.read_pet.ReadPetsResponse;
import org.groomi.groomidevbackend.database.pets.dto.update_pet.UpdatePetRequest;
import org.groomi.groomidevbackend.database.pets.dto.update_pet.UpdatePetResponse;
import org.groomi.groomidevbackend.shared_packages.api_response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pets")
public class PetController {

    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    @PostMapping("/read-customer-pets")
    public ResponseEntity<ApiResponse<ReadPetsResponse>> getPetsList(
            @Valid @RequestBody
            ReadPetsRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "retrieved pet profile",
                        petService.getPetsList(request)
                ));
    }


    @PostMapping("/read-pet")
    public ResponseEntity<ApiResponse<ReadPetProfileResponse>> getPetProfile(
            @Valid @RequestBody
            ReadPetProfileRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "retrieved pet profile",
                        petService.getPetProfile(request)
                ));
    }

    @PostMapping("/update-pet")
    public ResponseEntity<ApiResponse<UpdatePetResponse>> updatePet(
            @Valid @RequestBody
            UpdatePetRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "updated pet successfully",
                        petService.updatePet(request)
                ));
    }

    @PostMapping("/delete-pet")
    public ResponseEntity<ApiResponse<DeletePetResponse>> deletePet(
            @Valid @RequestBody
            DeletePetRequest request
    ) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Pet deleted successfully",
                        petService.deletePet(request)));
    }


    @PostMapping("/create-pet")
    public ResponseEntity<ApiResponse<CreatePetResponse>> createPet(
            @Valid @RequestBody
            CreatePetRequest request
    ) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Pet deleted successfully",
                        petService.createPet(request)));
    }
}


