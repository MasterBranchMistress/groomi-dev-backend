package org.groomi.groomidevbackend.database.customers.dto.read_customer;

import java.util.UUID;

public record ReadPetOwnerResponse(
        UUID id,
        String firstName,
        String lastName,
        String phoneNumber,
        String email,
        String photoUrl
) {
}
