package org.groomi.groomidevbackend.metadata.pet_owners;

import org.groomi.groomidevbackend.auth.token_generator.JwtService;
import org.groomi.groomidevbackend.dashboard.UserDashboard;
import org.groomi.groomidevbackend.dashboard.UserDashboardRepository;
import org.groomi.groomidevbackend.metadata.pet_owners.dto.create_pet_owner.CreatePetOwnerRequest;
import org.groomi.groomidevbackend.metadata.pet_owners.dto.create_pet_owner.CreatePetOwnerResponse;
import org.groomi.groomidevbackend.metadata.pet_owners.dto.delete_pet_owner.DeletePetOwnerRequest;
import org.groomi.groomidevbackend.metadata.pet_owners.dto.delete_pet_owner.DeletePetOwnerResponse;
import org.groomi.groomidevbackend.metadata.pet_owners.dto.read_pet_owner.ReadPetOwnerRequest;
import org.groomi.groomidevbackend.metadata.pet_owners.dto.read_pet_owner.ReadPetOwnerResponse;
import org.groomi.groomidevbackend.metadata.pet_owners.dto.update_pet_owner.UpdatePetOwnerRequest;
import org.groomi.groomidevbackend.metadata.pet_owners.dto.update_pet_owner.UpdatePetOwnerResponse;
import org.groomi.groomidevbackend.metadata.pet_owners.exception_handlers.PetOwnerDoesNotExistException;
import org.groomi.groomidevbackend.metadata.pet_owners.exception_handlers.UnauthorizedGroomerAction_OWNERS;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class PetOwnerService {

    private final UserDashboardRepository userDashboardRepository;
    private final PetOwnerRepository petOwnerRepository;
    private final JwtService jwtService;

    public PetOwnerService(
            PetOwnerRepository petOwnerRepository, JwtService jwtService, UserDashboardRepository userDashboardRepository
    ) {
        this.petOwnerRepository = petOwnerRepository;
        this.jwtService = jwtService;
        this.userDashboardRepository =  userDashboardRepository;
    }
    public ReadPetOwnerResponse readPetOwner(ReadPetOwnerRequest request) {
        UUID groomerId =  jwtService.extractUserId(request.getGroomerToken());
        PetOwner petOwnerData = petOwnerRepository.findById(request.getOwnerId())
                .orElseThrow(PetOwnerDoesNotExistException::new);
        boolean isNotAuthorized = !petOwnerRepository.isOwnersDesignatedGroomer(groomerId, petOwnerData.getGroomerId());
        if(isNotAuthorized) throw new UnauthorizedGroomerAction_OWNERS("You do not have permission to view this pet owner's data." + petOwnerData.getGroomerId().toString() + " is not equal to " + groomerId);
        return new ReadPetOwnerResponse(petOwnerData.getFirstName(), petOwnerData.getLastName(), petOwnerData.getPhoneNumber()
        , petOwnerData.getEmail(), petOwnerData.getOwnerPhotoUrl(), petOwnerData.getGroomerId());
    }

    public CreatePetOwnerResponse createPetOwner(CreatePetOwnerRequest request){
        UUID userId =  jwtService.extractUserId(request.getGroomerToken());
        UserDashboard user = userDashboardRepository.getReferenceById(userId);
        boolean userDoesNotExistOrIsInvalid = user.getId().toString().isEmpty();
        PetOwner petOwner =  new PetOwner(request.getFirstName(), request.getLastName(), request.getEmail(), request.getPhoneNumber(), request.getPetOwnerPhotoUrl(), userId);
        if(userDoesNotExistOrIsInvalid) throw new UnauthorizedGroomerAction_OWNERS("you do not have permission to create a pet owner.");
        petOwnerRepository.save(petOwner);
        return new CreatePetOwnerResponse("Successfully created new pet owner.");
    }

    public DeletePetOwnerResponse deletePetOwner(DeletePetOwnerRequest request){
        UUID userId =  jwtService.extractUserId(request.getGroomerToken());
        PetOwner petOwnerData = petOwnerRepository.findById(request.getOwnerId())
                .orElseThrow(PetOwnerDoesNotExistException::new);
        boolean isNotAuthorized = !petOwnerRepository.isOwnersDesignatedGroomer(userId, petOwnerData.getGroomerId());
        if (isNotAuthorized) throw new UnauthorizedGroomerAction_OWNERS("You do not have permission to alter this owner.");
        petOwnerRepository.delete(petOwnerData);
        return new DeletePetOwnerResponse("owner has successfully been deleted.");
    }

    public UpdatePetOwnerResponse updatePetOwner(UpdatePetOwnerRequest request){
        UUID userId = jwtService.extractUserId(request.getGroomerToken());
        PetOwner petOwnerData = petOwnerRepository.findById(request.getOwnerId())
                .orElseThrow(PetOwnerDoesNotExistException::new);
        boolean isNotAuthorized = !petOwnerRepository.isOwnersDesignatedGroomer(userId, petOwnerData.getGroomerId());
        if (isNotAuthorized) throw new UnauthorizedGroomerAction_OWNERS("You do not have permission to alter this owner.");
        petOwnerData.setFirstName(request.getPetOwner().getFirstName().isEmpty() ? petOwnerData.getFirstName() : request.getPetOwner().getFirstName());
        petOwnerData.setLastName(request.getPetOwner().getLastName().isEmpty() ? petOwnerData.getLastName() : request.getPetOwner().getLastName());
        petOwnerData.setEmail(request.getPetOwner().getEmail().isEmpty() ? petOwnerData.getEmail() : request.getPetOwner().getEmail());
        petOwnerData.setPhoneNumber(request.getPetOwner().getPhoneNumber().isEmpty() ? petOwnerData.getPhoneNumber() : request.getPetOwner().getPhoneNumber());
        petOwnerData.setOwnerPhotoUrl(request.getPetOwner().getOwnerPhotoUrl().isEmpty() ? petOwnerData.getOwnerPhotoUrl() : request.getPetOwner().getOwnerPhotoUrl());
        petOwnerData.setUpdatedAt(Instant.now());
        petOwnerRepository.save(petOwnerData);
        return new UpdatePetOwnerResponse("Pet owner updated successfully");
    }
}

