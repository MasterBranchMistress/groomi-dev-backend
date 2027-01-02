package org.groomi.groomidevbackend.notifications.dto.read;

import org.groomi.groomidevbackend.notifications.enums.NotificationType;
import org.groomi.groomidevbackend.notifications.enums.ReferenceType;

import java.util.UUID;

public record ReadNotificationResponse(
        UUID id,
        String title,
        String message,
        NotificationType notificationType,
        ReferenceType referenceType,
        Boolean isRead
){}
