package com.elca.elcaconnect.healthmeasurement.repository;

import com.elca.elcaconnect.healthmeasurement.entity.HealthMeasurement;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface HealthMeasurementRepository  extends JpaRepository<HealthMeasurement, UUID>,
        JpaSpecificationExecutor<HealthMeasurement> {


    @EntityGraph(attributePaths = {"device", "elderProfile"})
    List<HealthMeasurement> findAllByDevice_DeviceIdAndSampleIdIn(UUID deviceId, Collection<UUID> sampleIds);

    @EntityGraph(attributePaths = {"device", "elderProfile"})
    Optional<HealthMeasurement> findFirstByElderProfile_IdOrderByMeasuredAtDesc(UUID elderProfileId);
}
