package org.groomi.groomidevbackend.metadata.pet_owners.dto.delete_pet_owner;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class DeletePetOwnerRequest {
    UUID ownerId;
    String groomerToken;
}
