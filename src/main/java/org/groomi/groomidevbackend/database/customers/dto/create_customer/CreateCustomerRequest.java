package org.groomi.groomidevbackend.database.customers.dto.create_customer;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateCustomerRequest {
    String firstName;
    String lastName;
    String email;
    String phoneNumber;
    String photoUrl;
    String groomerToken;
}
