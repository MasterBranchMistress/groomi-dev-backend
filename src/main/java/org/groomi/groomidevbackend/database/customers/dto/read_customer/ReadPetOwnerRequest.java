package org.groomi.groomidevbackend.database.customers.dto.read_customer;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class ReadPetOwnerRequest {
    private  UUID ownerId;
    private String groomerToken;
}
