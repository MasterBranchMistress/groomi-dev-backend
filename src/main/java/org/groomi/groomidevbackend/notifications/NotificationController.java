package org.groomi.groomidevbackend.notifications;

import jakarta.validation.Valid;
import org.groomi.groomidevbackend.notifications.dto.read.ReadNotificationsRequest;
import org.groomi.groomidevbackend.notifications.dto.read.ReadNotificationsResponse;
import org.groomi.groomidevbackend.shared_packages.api_response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/read-notifications")
    public ResponseEntity<ApiResponse<ReadNotificationsResponse>> readNotifications(
            @Valid @RequestBody ReadNotificationsRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Retrieved notifications",
                        notificationService.readNotifications(request)
                ));
    }
}


