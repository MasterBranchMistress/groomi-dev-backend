package org.groomi.groomidevbackend.database.services.dto.read_service;

import software.amazon.awssdk.services.s3.endpoints.internal.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ReadServiceResponse(
        UUID serviceId,
        String name,
        String description,
        BigDecimal price,
        Integer duration,
        Boolean isActive,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
//private UUID businessId;
//private String name;
//private String description;
//private BigDecimal price;
//private Integer duration;
//private Boolean isActive;
//private LocalDateTime createdAt;
//private LocalDateTime updatedAt;
//private String groomerToken;