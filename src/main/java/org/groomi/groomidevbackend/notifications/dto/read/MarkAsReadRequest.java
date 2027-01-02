package org.groomi.groomidevbackend.notifications.dto.read;

import lombok.Data;

import java.util.UUID;

@Data
public class MarkAsReadRequest {
    UUID notificationId;
}
