package org.groomi.groomidevbackend.dashboard.dto.delete;

import lombok.Data;

import java.util.UUID;

@Data
public class DeleteUserRequest {
    UUID userId;
    String groomerToken;
}
