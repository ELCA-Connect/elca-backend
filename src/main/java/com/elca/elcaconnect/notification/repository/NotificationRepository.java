package com.elca.elcaconnect.notification.repository;

import com.elca.elcaconnect.notification.entity.Notification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface NotificationRepository  extends JpaRepository<Notification, UUID> {

    @EntityGraph(attributePaths = "elderProfile")
    Optional<Notification> findByDeduplicationKey(String deduplicationKey);

    boolean existsByDeduplicationKey(String deduplicationKey);
}
