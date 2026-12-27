package org.groomi.groomidevbackend.database.business.dto.read;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public record ReadBusinessResponse(
        UUID id,
        UUID businessGroupId,
        String name,
        String email,
        String phoneNumber,
        String addressLine1,
        String addressLine2,
        String city,
        String state,
        String postalCode,
        String country,
        String businessLogo,
        Optional<List<BusinessMemberDropdownOption>> memberList
) {
}
