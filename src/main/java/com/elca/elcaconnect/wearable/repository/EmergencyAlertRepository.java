package com.elca.elcaconnect.wearable.repository;

import com.elca.elcaconnect.wearable.entity.EmergencyAlert;
import com.elca.elcaconnect.wearable.enums.EmergencyAlertStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmergencyAlertRepository extends JpaRepository<EmergencyAlert, UUID>,
        JpaSpecificationExecutor<EmergencyAlert> {
    @EntityGraph(attributePaths = {"device", "elderProfile"})
    Optional<EmergencyAlert> findByDevice_DeviceIdAndEventId(UUID deviceId, UUID eventId);

    @EntityGraph(attributePaths = {"device", "elderProfile"})
    Optional<EmergencyAlert> findByAlertIdAndElderProfile_Id(UUID alertId, UUID elderProfileId);

    @EntityGraph(attributePaths = {"device", "elderProfile"})
    Page<EmergencyAlert> findAllByElderProfile_IdOrderByReceivedAtDesc(UUID elderProfileId, Pageable pageable);

    @EntityGraph(attributePaths = {"device", "elderProfile"})
    Page<EmergencyAlert> findAllByElderProfile_IdAndStatusOrderByReceivedAtDesc(UUID elderProfileId, EmergencyAlertStatus status,
                                                                                Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT alert
            FROM EmergencyAlert alert
            JOIN FETCH alert.device
            JOIN FETCH alert.elderProfile
            LEFT JOIN FETCH alert.acknowledgedBy
            LEFT JOIN FETCH alert.closedBy
            WHERE alert.alertId = :alertId
              AND alert.elderProfile.id = :elderProfileId
            """)
    Optional<EmergencyAlert> findByIdForStatusUpdate(
            @Param("elderProfileId") UUID elderProfileId,
            @Param("alertId") UUID alertId
    );
}
