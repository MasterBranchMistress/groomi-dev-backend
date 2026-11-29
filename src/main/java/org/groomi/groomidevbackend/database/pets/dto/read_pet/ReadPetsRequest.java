package org.groomi.groomidevbackend.database.pets.dto.read_pet;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class ReadPetsRequest {
    private UUID customerId;
    private String groomerToken;
}
