package org.groomi.groomidevbackend.database.business.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BusinessGroupsRepository
        extends JpaRepository<BusinessGroups, UUID> {
}