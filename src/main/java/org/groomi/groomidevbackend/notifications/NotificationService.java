package org.groomi.groomidevbackend.notifications;

import org.groomi.groomidevbackend.auth.token_generator.JwtService;
import org.groomi.groomidevbackend.database.business.repository.BusinessGroupsRepository;
import org.groomi.groomidevbackend.database.business.repository.BusinessMembersRepository;
import org.groomi.groomidevbackend.database.pets.repository.PetRepository;
import org.groomi.groomidevbackend.notifications.dto.create.CreateNotificationRequest;
import org.groomi.groomidevbackend.notifications.dto.create.CreateNotificationResponse;
import org.groomi.groomidevbackend.notifications.dto.read.*;
import org.groomi.groomidevbackend.notifications.enums.NotificationType;
import org.groomi.groomidevbackend.notifications.enums.ReferenceType;
import org.groomi.groomidevbackend.notifications.repository.NotificationRepository;
import org.groomi.groomidevbackend.notifications.repository.Notifications;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final PetRepository petRepository;
    private final BusinessMembersRepository businessMembersRepository;
    private final BusinessGroupsRepository businessGroupsRepository;
    private final JwtService jwtService;

    public NotificationService(
            NotificationRepository notificationRepository,
            PetRepository petRepository,
            BusinessMembersRepository businessMembersRepository,
            BusinessGroupsRepository businessGroupsRepository,
            JwtService jwtService
    ) {
        this.notificationRepository = notificationRepository;
        this.petRepository = petRepository;
        this.businessMembersRepository = businessMembersRepository;
        this.businessGroupsRepository = businessGroupsRepository;
        this.jwtService = jwtService;
    }

    public ReadNotificationsResponse readNotifications(
            ReadNotificationsRequest request
    ){
        var groomerId = jwtService.extractUserId(
                request.getGroomerToken()
        );
        var membership = businessMembersRepository
                .findByUserId(groomerId)
                .orElseThrow(() ->
                        new RuntimeException("Business membership not found.")
                );
        var businessGroup = businessGroupsRepository
                .findById(membership.getBusinessGroupId())
                .orElseThrow(() ->
                        new RuntimeException("Business group not found.")
                );
        var results = notificationRepository.findAllByUserId(membership.getUserId()).orElseThrow();

        List<ReadNotificationResponse> notifications =  results.stream().map(notification -> new ReadNotificationResponse(
                notification.getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getNotificationType(),
                notification.getReferenceType(),
                notification.isRead()
        )).toList();
        return new ReadNotificationsResponse(notifications);
    }

    public CreateNotificationResponse createNotification(
            UUID recipientId,
            UUID businessId,
            UUID referenceId,
            String title,
            String message,
            NotificationType notificationType,
            ReferenceType referenceType
    ){
        Notifications notification = new Notifications();
        notification.setUserId(recipientId);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setNotificationType(notificationType);
        notification.setReferenceType(referenceType);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setBusinessId(businessId);
        notification.setReferenceId(referenceId);
        notificationRepository.save(notification);
        return new CreateNotificationResponse("Notification created successfully");
    }

    public MarkAsReadResponse markAsRead(
            UUID notificationId
    ){
        var notification = notificationRepository.findById(notificationId).orElseThrow();
        notification.setRead(true);
        notificationRepository.save(notification);
        return new MarkAsReadResponse("Notification marked successfully");
    }
}


