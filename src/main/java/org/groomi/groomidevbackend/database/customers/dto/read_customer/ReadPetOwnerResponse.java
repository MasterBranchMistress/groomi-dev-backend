package org.groomi.groomidevbackend.database.customers.dto.read_customer;

public record ReadPetOwnerResponse(String firstName,
                                   String lastName,
                                   String phoneNumber,
                                   String email,
                                   String photoUrl
) {
}
