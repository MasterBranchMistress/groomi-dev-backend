package org.groomi.groomidevbackend.database.pets.dto.read_pet;

import java.util.List;

public record ReadPetsResponse(List<ReadPetProfileResponse> pets) {
}
