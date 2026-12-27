package org.groomi.groomidevbackend.database.business.dto.update;

import lombok.Data;

import java.util.UUID;

@Data
public class UpdateBusinessRequest {
    UUID businessId;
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
