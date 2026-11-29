package org.groomi.groomidevbackend.database.pets.dto.read_pet;

import org.groomi.groomidevbackend.database.pets.repository.PetGender;
import org.groomi.groomidevbackend.database.pets.repository.PetSpecies;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ReadPetProfileResponse(
        UUID id,
        UUID customerId,
        String name,
        PetSpecies species,
        String breed,
        PetGender gender,
        LocalDate dateOfBirth,
        BigDecimal weight,
        String notes,
        String photoUrl

) {
}

