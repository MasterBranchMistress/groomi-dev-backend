package org.groomi.groomidevbackend.notifications.dto.create;

import lombok.Data;
import org.groomi.groomidevbackend.notifications.enums.NotificationType;
import org.groomi.groomidevbackend.notifications.enums.ReferenceType;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class CreateNotificationRequest {
    UUID recipientId;
    UUID businessId;
    UUID referenceId;
    String title;
    String message;
    NotificationType notificationType;
    ReferenceType referenceType;
}
