package org.groomi.groomidevbackend.database.business.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BusinessMembersRepository
        extends JpaRepository<BusinessMembers, UUID> {

    Optional<BusinessMembers> findByUserId(UUID userId);
}
