package org.groomi.groomidevbackend.database.services.dto.read_service;

import lombok.Data;

import java.util.UUID;

@Data
public class ReadAllServicesRequest {
    private UUID businessId;
    private String groomerToken;
}
