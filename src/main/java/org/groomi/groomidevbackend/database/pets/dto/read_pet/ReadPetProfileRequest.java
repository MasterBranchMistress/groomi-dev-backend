package org.groomi.groomidevbackend.database.pets.dto.read_pet;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class ReadPetProfileRequest {
    private UUID id;
    private String groomerToken;
}
