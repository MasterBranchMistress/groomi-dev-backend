package org.groomi.groomidevbackend.database.customers.dto.update_customer;

import lombok.Getter;
import lombok.Setter;
import org.groomi.groomidevbackend.database.customers.repository.Customer;

import java.util.UUID;

@Getter
@Setter
public class UpdatePetOwnerRequest {
    UUID ownerId;
    Customer customer;
    String groomerToken;
}


//"ownerId":".....",
//"petOwner":{
//    "firstName": "....",
//    "lastName": "...."
// },
//"groomerToken":"...."
