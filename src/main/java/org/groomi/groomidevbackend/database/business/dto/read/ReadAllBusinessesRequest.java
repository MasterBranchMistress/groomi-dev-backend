package org.groomi.groomidevbackend.database.business.dto.read;

import lombok.Data;

import java.util.UUID;

@Data
public class ReadAllBusinessesRequest {
    UUID businessGroupId;
    String groomerToken;
}