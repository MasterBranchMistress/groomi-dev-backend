package org.groomi.groomidevbackend.database.services.dto.update_service;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class UpdateServiceRequest {
    private UUID serviceId;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer duration;
    private Boolean isActive;
    private String groomerToken;
}
