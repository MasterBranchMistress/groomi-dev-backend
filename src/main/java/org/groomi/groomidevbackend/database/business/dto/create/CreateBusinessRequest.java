package org.groomi.groomidevbackend.database.business.dto.create;

import lombok.Data;

import java.util.UUID;

@Data
public class CreateBusinessRequest {
    UUID businessGroupId;
    String name;
    String email;
    String phoneNumber;
    String addressLine1;
    String addressLine2;
    String city;
    String state;
    String postalCode;
    String country;
    String businessLogo;
    String groomerToken;
}
