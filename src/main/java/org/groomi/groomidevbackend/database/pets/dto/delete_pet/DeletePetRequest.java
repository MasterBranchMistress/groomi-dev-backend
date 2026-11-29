package org.groomi.groomidevbackend.database.pets.dto.delete_pet;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class DeletePetRequest {
    private UUID petId;
    private String groomerToken;
}
