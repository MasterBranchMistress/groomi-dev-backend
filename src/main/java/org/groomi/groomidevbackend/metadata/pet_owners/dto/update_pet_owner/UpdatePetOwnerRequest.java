package org.groomi.groomidevbackend.metadata.pet_owners.dto.update_pet_owner;

import lombok.Getter;
import lombok.Setter;
import org.groomi.groomidevbackend.metadata.pet_owners.PetOwner;

import java.util.UUID;

@Getter
@Setter
public class UpdatePetOwnerRequest {
    UUID ownerId;
    PetOwner petOwner;
    String groomerToken;
}


//"ownerId":".....",
//"petOwner":{
//    "firstName": "....",
//    "lastName": "...."
// },
//"groomerToken":"...."
