package org.groomi.groomidevbackend.database.services.repository;

import org.groomi.groomidevbackend.database.pets.repository.Pet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ServiceRepository extends JpaRepository<GroomingService, UUID> {
    List<GroomingService> findAllByBusinessId(
            UUID businessId
    );
}
