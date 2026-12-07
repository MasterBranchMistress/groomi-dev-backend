package org.groomi.groomidevbackend.database.services.dto.read_service;

import lombok.Data;

import java.util.UUID;

@Data
public class ReadServiceRequest {
    private UUID serviceId;
    private String groomerToken;
}
