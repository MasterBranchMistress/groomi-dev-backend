package org.groomi.groomidevbackend.notifications;

import org.groomi.groomidevbackend.auth.token_generator.JwtService;
import org.groomi.groomidevbackend.database.business.repository.BusinessGroupsRepository;
import org.groomi.groomidevbackend.database.business.repository.BusinessMembersRepository;
import org.groomi.groomidevbackend.database.pets.repository.PetRepository;
import org.groomi.groomidevbackend.notifications.dto.read.ReadNotificationResponse;
import org.groomi.groomidevbackend.notifications.dto.read.ReadNotificationsRequest;
import org.groomi.groomidevbackend.notifications.dto.read.ReadNotificationsResponse;
import org.groomi.groomidevbackend.notifications.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import java.util.List;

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
                notification.isRead()
        )).toList();
        return new ReadNotificationsResponse(notifications);
    }
}


