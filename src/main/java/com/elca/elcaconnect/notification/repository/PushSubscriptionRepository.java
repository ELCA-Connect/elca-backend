package com.elca.elcaconnect.notification.repository;

import com.elca.elcaconnect.notification.entity.PushSubscription;
import com.elca.elcaconnect.notification.enums.PushSubscriptionStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PushSubscriptionRepository extends JpaRepository<PushSubscription, UUID> {

    @EntityGraph(attributePaths = "appUser")
    Optional<PushSubscription> findByDeviceId(String deviceId);

    @EntityGraph(attributePaths = "appUser")
    Optional<PushSubscription> findByAppUser_IdAndDeviceId(UUID appUserId, String deviceId);

    @EntityGraph(attributePaths = "appUser")
    Optional<PushSubscription> findByFirebaseInstallationId(String firebaseInstallationId);

    @EntityGraph(attributePaths = "appUser")
    List<PushSubscription> findAllByAppUser_IdOrderByCreatedAtDesc(UUID appUserId);

    @EntityGraph(attributePaths = "appUser")
    List<PushSubscription> findAllByAppUser_IdAndStatusOrderByCreatedAtDesc(UUID appUserId, PushSubscriptionStatus status);

    @EntityGraph(attributePaths = "appUser")
    List<PushSubscription> findAllByAppUser_IdAndStatus(UUID appUserId, PushSubscriptionStatus status);

    @EntityGraph(attributePaths = "appUser")
    List<PushSubscription> findAllByAppUser_IdInAndStatus(Collection<UUID> appUserIds, PushSubscriptionStatus status);
}
