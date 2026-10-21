package com.elca.elcaconnect.elderprofile.repository;

import com.elca.elcaconnect.elderprofile.entity.ElderProfile;
import com.elca.elcaconnect.elderprofile.enums.ElderProfileStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ElderProfileRepository extends JpaRepository<ElderProfile, UUID> {
    Optional<ElderProfile> findByIdAndStatus(UUID id, ElderProfileStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ElderProfile> findOneById(UUID elderProfileId);
}
