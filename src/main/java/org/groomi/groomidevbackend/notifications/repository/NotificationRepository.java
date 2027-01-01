package org.groomi.groomidevbackend.notifications.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notifications, UUID> {
    Optional<List<Notifications>> findAllByUserId(UUID userId);
}


