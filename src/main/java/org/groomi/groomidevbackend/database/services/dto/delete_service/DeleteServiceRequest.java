package org.groomi.groomidevbackend.database.services.dto.delete_service;

import lombok.Data;

import java.util.UUID;

@Data
public class DeleteServiceRequest {
    private UUID serviceId;
    private String groomerToken;
}
