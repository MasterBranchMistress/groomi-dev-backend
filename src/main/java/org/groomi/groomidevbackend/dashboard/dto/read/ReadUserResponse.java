package org.groomi.groomidevbackend.dashboard.dto.read;

import org.groomi.groomidevbackend.dashboard.enums.ThemePreference;
import org.groomi.groomidevbackend.database.business.repository.UserType;

import java.util.UUID;

public record ReadUserResponse(
        UUID userId,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String photoUrl,
        UUID businessGroupId,
        UUID businessId,
        String businessGroupName,
        String businessName,
        ThemePreference themePreference,
        UserType userType
) {
}

//UUID userId;
//String firstName;
//String lastName;
//String email;
//String photoUrl;
//UUID businessGroupId;
//UUID businessId;
//String businessGroupName;
//String businessName;
//UserType userType;
//String groomerToken;


