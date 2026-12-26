package org.groomi.groomidevbackend.database.business.repository;

import org.groomi.groomidevbackend.database.business.dto.read.ReadBusinessResponse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BusinessesRepository
        extends JpaRepository<Businesses, UUID> {

    Optional<Businesses> findFirstByBusinessGroupId(UUID businessGroupId);
    Optional<Businesses> findByIdAndBusinessGroupId(UUID businessId, UUID businessGroupId);
    List<Businesses> findAllByBusinessGroupId(UUID businessGroupId);
}