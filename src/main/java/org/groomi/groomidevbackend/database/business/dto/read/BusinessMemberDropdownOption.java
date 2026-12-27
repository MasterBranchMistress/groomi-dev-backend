package org.groomi.groomidevbackend.database.business.dto.read;

import org.groomi.groomidevbackend.database.business.repository.UserType;

import java.util.UUID;

public record BusinessMemberDropdownOption(
        UUID memberId,
        UUID groomerId,
        String groomerFirstName,
        String groomerLastName,
        String photoUrl,
        UserType userType

) {
}
