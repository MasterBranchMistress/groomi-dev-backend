package org.groomi.groomidevbackend.dashboard.dto.read;

import lombok.Data;

import java.util.UUID;

@Data
public class ReadUserRequest {
    UUID userId;
    String groomerToken;
}
