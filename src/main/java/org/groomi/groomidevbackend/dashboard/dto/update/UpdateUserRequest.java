package org.groomi.groomidevbackend.dashboard.dto.update;

import lombok.Data;
import org.groomi.groomidevbackend.database.business.repository.UserType;

import java.util.UUID;

@Data
public class UpdateUserRequest {
    UUID userId;
    String firstName;
    String lastName;
    String email;
    String phoneNumber;
    String photoUrl;
    String groomerToken;
}
//String firstName,
//String lastName,
//String email,
//String photoUrl,
//UUID businessGroupId,
//UUID businessId,
//String businessGroupName,
//String businessName,
//UserType userType,
//Boolean emailVerified

