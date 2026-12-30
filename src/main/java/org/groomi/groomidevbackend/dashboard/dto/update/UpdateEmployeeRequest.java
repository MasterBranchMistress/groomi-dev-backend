package org.groomi.groomidevbackend.dashboard.dto.update;

import lombok.Data;
import org.groomi.groomidevbackend.database.business.repository.UserType;

import java.util.UUID;

@Data
public class UpdateEmployeeRequest {
    UUID employeeId;
    String firstName;
    String lastName;
    String email;
    String phoneNumber;
    UUID businessId;
    UserType userType;
    String groomerToken;
}
