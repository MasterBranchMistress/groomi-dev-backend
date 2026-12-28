package org.groomi.groomidevbackend.database.business.dto.delete;

import lombok.Data;

import java.util.UUID;

@Data
public class DeleteBusinessRequest {
    UUID businessId;
    String groomerToken;
}
