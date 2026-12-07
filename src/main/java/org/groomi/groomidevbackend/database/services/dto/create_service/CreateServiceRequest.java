package org.groomi.groomidevbackend.database.services.dto.create_service;

import jakarta.persistence.*;
import lombok.Data;
import org.groomi.groomidevbackend.database.business.repository.Businesses;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class CreateServiceRequest {
    private UUID businessId;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer duration;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String groomerToken;
}
//@Id
//@GeneratedValue(strategy = GenerationType.UUID)
//private UUID id;
//
//@ManyToOne(fetch = FetchType.LAZY)
//@JoinColumn(name = "business_id", nullable = false)
//private Businesses business;
//
//@Column(name = "name", nullable = false, length = 100)
//private String name;
//
//@Column(name = "description", columnDefinition = "TEXT")
//private String description;
//
//@Column(name = "price", nullable = false, precision = 10, scale = 2)
//private BigDecimal price;
//
//@Column(name = "duration_minutes")
//private Integer durationMinutes;
//
//@Column(name = "is_active", nullable = false)
//private boolean isActive = true;
//
//@CreationTimestamp
//@Column(name = "created_at", nullable = false, updatable = false)
//private LocalDateTime createdAt;
//
//@UpdateTimestamp
//@Column(name = "updated_at", nullable = false)
//private LocalDateTime updatedAt;
