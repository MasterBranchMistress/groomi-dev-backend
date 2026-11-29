package org.groomi.groomidevbackend.database.customers.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {
    boolean existsByBusinessGroupIdAndId(UUID businessGroupId, UUID customerId);
    List<Customer> findAllByBusinessGroupId(UUID businessGroupId);
}
