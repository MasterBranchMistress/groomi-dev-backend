package org.groomi.groomidevbackend.database.pets;

import org.groomi.groomidevbackend.auth.token_generator.JwtService;
import org.groomi.groomidevbackend.database.business.repository.BusinessGroupsRepository;
import org.groomi.groomidevbackend.database.business.repository.BusinessMembers;
import org.groomi.groomidevbackend.database.business.repository.BusinessMembersRepository;
import org.groomi.groomidevbackend.database.business.repository.UserType;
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
import org.groomi.groomidevbackend.database.pets.repository.Pet;
import org.groomi.groomidevbackend.database.pets.repository.PetRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PetService {

    private final PetRepository petRepository;
    private final BusinessMembersRepository businessMembersRepository;
    private final BusinessGroupsRepository businessGroupsRepository;
    private final JwtService jwtService;

    public PetService(
            PetRepository petRepository,
            BusinessMembersRepository businessMembersRepository,
            BusinessGroupsRepository businessGroupsRepository,
            JwtService jwtService
    ) {
        this.petRepository = petRepository;
        this.businessMembersRepository = businessMembersRepository;
        this.businessGroupsRepository = businessGroupsRepository;
        this.jwtService = jwtService;
    }

    public UpdatePetResponse updatePet(UpdatePetRequest request){
        UUID groomerId =  jwtService.extractUserId(request.getGroomerToken());
        var membership =  businessMembersRepository.findByUserId(groomerId)
                .orElseThrow(() -> new RuntimeException("Groomer doesn't belong to a company"));
        Pet currentPet = petRepository
                .findById(
                        request.getId()
                )
                .orElseThrow(() ->
                        new RuntimeException("Pet not found"));
        Pet existingPet =  updatePet(currentPet, request);
        petRepository.save(existingPet);
        return new UpdatePetResponse("Pet successfully updated");
    }

    public CreatePetResponse createPet(CreatePetRequest request){
        UUID groomerId =  jwtService.extractUserId(request.getGroomerToken());
        var membership =  businessMembersRepository.findByUserId(groomerId)
                .orElseThrow(() -> new RuntimeException("Groomer doesn't belong to a company"));
        Pet newPet = getPet(request, membership);
        petRepository.save(newPet);
        return new CreatePetResponse("Pet successfully created");
    }

    private static @NonNull Pet getPet(
            CreatePetRequest request,
            BusinessMembers membership
    ) {
        Pet newPet = new Pet();

        newPet.setCustomerId(request.getCustomerId());
        newPet.setBusinessGroupId(membership.getBusinessGroupId());
        newPet.setName(request.getName());
        newPet.setBreed(request.getBreed());
        newPet.setSpecies(request.getSpecies());
        newPet.setWeight(request.getWeight());
        newPet.setGender(request.getGender());
        newPet.setDateOfBirth(request.getDateOfBirth());
        newPet.setNotes(request.getNotes());
        newPet.setPhotoUrl(request.getPhotoUrl());
        newPet.setCreatedAt(Instant.now());
        newPet.setUpdatedAt(Instant.now());
        return newPet;
    }


    private static @NonNull Pet updatePet(
            Pet existingPet,
            UpdatePetRequest request
    ) {
        existingPet.setName(request.getName());
        existingPet.setBreed(request.getBreed());
        existingPet.setSpecies(request.getSpecies());
        existingPet.setGender(request.getGender());
        existingPet.setDateOfBirth(request.getDateOfBirth());
        existingPet.setWeight(request.getWeight());
        existingPet.setNotes(request.getNotes());
        existingPet.setPhotoUrl(request.getPhotoUrl());
        return existingPet;
    }


    public DeletePetResponse deletePet(DeletePetRequest request){
        UUID groomerId = jwtService.extractUserId(request.getGroomerToken());
        var membership = businessMembersRepository.findByUserId(groomerId)
                .orElseThrow(() ->
                        new RuntimeException("Business membership not found.")
                );
        if(membership.getUserType().equals(UserType.EMPLOYEE)){
            throw new RuntimeException("employee isn't allowed to delete this pet.");
        }
        Optional<Pet> pet =  petRepository.findById(request.getPetId());
        if(pet.isEmpty()){
            throw new RuntimeException("Pet doesn't exist.");
        }
        Pet currentPet = pet.get();
        if(!currentPet.getBusinessGroupId().equals(membership.getBusinessGroupId())){
            throw new RuntimeException("Pet does not belong to this company.");
        }
        petRepository.delete(currentPet);
        return new DeletePetResponse("Pet deleted successfully");
    }

    public ReadPetsResponse getPetsList(ReadPetsRequest request) {

        UUID groomerId = jwtService.extractUserId(request.getGroomerToken());

        var membership = businessMembersRepository.findByUserId(groomerId)
                .orElseThrow(() ->
                        new RuntimeException("Business membership not found.")
                );

        var businessGroup = businessGroupsRepository.findById(
                membership.getBusinessGroupId()
        ).orElseThrow();

        List<Pet> pets = petRepository.findAllByCustomerIdAndBusinessGroupId(
                request.getCustomerId(),
                businessGroup.getId()
        );

        List<ReadPetProfileResponse> petsResponse = pets.stream()
                .map(pet -> new ReadPetProfileResponse(
                        pet.getId(),
                        pet.getCustomerId(),
                        pet.getName(),
                        pet.getSpecies(),
                        pet.getBreed(),
                        pet.getGender(),
                        pet.getDateOfBirth(),
                        pet.getWeight(),
                        pet.getNotes(),
                        pet.getPhotoUrl()
                ))
                .toList();
        return new ReadPetsResponse(petsResponse);
    }


    public ReadPetProfileResponse getPetProfile(
            ReadPetProfileRequest request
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
        var pet = petRepository.findById(request.getId()).orElseThrow(() ->
                new RuntimeException("Pet not found"));
        return new ReadPetProfileResponse(
                pet.getId(),
                pet.getCustomerId(),
                pet.getName(),
                pet.getSpecies(),
                pet.getBreed(),
                pet.getGender(),
                pet.getDateOfBirth(),
                pet.getWeight(),
                pet.getPhotoUrl(),
                pet.getNotes()
        );
    }
}

