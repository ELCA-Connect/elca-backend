package com.elca.elcaconnect.wearable.repository;

import com.elca.elcaconnect.wearable.entity.EmergencyAlert;
import com.elca.elcaconnect.wearable.enums.EmergencyAlertStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmergencyAlertRepository extends JpaRepository<EmergencyAlert, UUID> {
    @EntityGraph(attributePaths = {"device", "elderProfile"})
    Optional<EmergencyAlert> findByDevice_DeviceIdAndEventId(UUID deviceId, UUID eventId);

    @EntityGraph(attributePaths = {"device", "elderProfile"})
    Optional<EmergencyAlert> findByAlertIdAndElderProfile_Id(UUID alertId, UUID elderProfileId);

    @EntityGraph(attributePaths = {"device", "elderProfile"})
    Page<EmergencyAlert> findAllByElderProfile_IdOrderByReceivedAtDesc(UUID elderProfileId, Pageable pageable);

    @EntityGraph(attributePaths = {"device", "elderProfile"})
    Page<EmergencyAlert> findAllByElderProfile_IdAndStatusOrderByReceivedAtDesc(UUID elderProfileId, EmergencyAlertStatus status,
                                                                                Pageable pageable);
}
