package org.groomi.groomidevbackend.database.business.dto.read;

import java.util.List;

public record ReadAllBusinessesResponse(
        List<ReadBusinessResponse> businesses
) {
}
