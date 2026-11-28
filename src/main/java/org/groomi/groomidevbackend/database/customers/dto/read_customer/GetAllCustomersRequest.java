package org.groomi.groomidevbackend.database.customers.dto.read_customer;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GetAllCustomersRequest {
    private String groomerToken;
}
