package org.groomi.groomidevbackend.database.customers.dto.read_customer;


import org.groomi.groomidevbackend.database.customers.repository.Customer;

import java.util.List;
import java.util.UUID;


public record GetAllCustomersResponse(
        List<ReadPetOwnerResponse> customers
) {
}
