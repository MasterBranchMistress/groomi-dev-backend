package org.groomi.groomidevbackend.database.dto.business;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Data
@Getter
@Setter
public class BusinessMetrics {
    UUID id;
    UUID businessId;
    UUID groomerId;
    String title;
    String value;
    String description;
}
