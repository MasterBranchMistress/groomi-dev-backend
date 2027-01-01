package org.groomi.groomidevbackend.notifications.dto.read;

import java.util.List;

public record ReadNotificationsResponse(
        List<ReadNotificationResponse> notifications
) {
}
