package org.groomi.groomidevbackend.database.pets.dto.update_pet;

import lombok.Getter;
import lombok.Setter;
import org.groomi.groomidevbackend.database.pets.repository.PetGender;
import org.groomi.groomidevbackend.database.pets.repository.PetSpecies;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
public class UpdatePetRequest {
    private UUID id;
    private UUID customerId;
    private String name;
    private PetSpecies species;
    private String breed;
    private PetGender gender;
    private LocalDate dateOfBirth;
    private BigDecimal weight;
    private String notes;
    private String photoUrl;
    private String groomerToken;
}
