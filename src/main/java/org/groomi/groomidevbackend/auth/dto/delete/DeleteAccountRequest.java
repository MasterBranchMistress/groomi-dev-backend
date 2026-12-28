package org.groomi.groomidevbackend.auth.dto.delete;

import lombok.Data;

import java.util.UUID;

@Data
public class DeleteAccountRequest {
    UUID groomerId;
    String groomerToken;
}
