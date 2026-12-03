package com.elca.elcaconnect.wearable.repository;

import com.elca.elcaconnect.wearable.entity.WearableDevice;
import com.elca.elcaconnect.wearable.enums.WearableDeviceStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WearableDeviceRepository extends JpaRepository<WearableDevice, UUID> {
    boolean existsByHardwareUid(String hardwareUid);

    @EntityGraph(attributePaths = "elderProfile")
    Optional<WearableDevice> findByDeviceIdAndElderProfile_Id(UUID deviceId, UUID elderProfileId);

    @EntityGraph(attributePaths = "elderProfile")
    List<WearableDevice>
    findAllByElderProfile_IdOrderByCreatedAtDesc(UUID elderProfileId);

    @EntityGraph(attributePaths = "elderProfile")
    List<WearableDevice>
    findAllByElderProfile_IdAndStatusOrderByCreatedAtDesc(UUID elderProfileId, WearableDeviceStatus status);

    @EntityGraph(attributePaths = "elderProfile")
    Optional<WearableDevice> findByDeviceId(UUID deviceId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = "elderProfile")
    @Query("""
        SELECT device
        FROM WearableDevice device
        WHERE device.deviceId = :deviceId
        """)
    Optional<WearableDevice> findByDeviceIdForProcessing(@Param("deviceId") UUID deviceId);
}
