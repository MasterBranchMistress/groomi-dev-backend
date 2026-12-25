package org.groomi.groomidevbackend.dashboard.dto.create;

import lombok.Data;
import org.groomi.groomidevbackend.database.business.repository.UserType;

import java.util.UUID;

@Data
public class CreateUserRequest {
    String firstName;
    String lastName;
    String email;
    String phoneNumber;
    String photoUrl;
    UUID businessId;
    UserType userType;
    String groomerToken;
}
