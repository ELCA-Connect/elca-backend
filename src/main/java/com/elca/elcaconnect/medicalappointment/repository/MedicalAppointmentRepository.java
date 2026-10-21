package com.elca.elcaconnect.medicalappointment.repository;

import com.elca.elcaconnect.medicalappointment.entity.MedicalAppointment;
import com.elca.elcaconnect.medicalappointment.enums.MedicalAppointmentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MedicalAppointmentRepository extends JpaRepository<MedicalAppointment, UUID> {

    @EntityGraph(attributePaths = {"elderProfile", "createdBy"})
    Optional<MedicalAppointment> findByAppointmentId(UUID appointmentId);

    @EntityGraph(attributePaths = {"elderProfile", "createdBy"})
    Page<MedicalAppointment> findAllByElderProfile_Id(UUID elderProfileId, Pageable pageable);

    @EntityGraph(attributePaths = {"elderProfile", "createdBy"})
    Page<MedicalAppointment> findAllByElderProfile_IdAndStatus(UUID elderProfileId, MedicalAppointmentStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"elderProfile", "createdBy"})
    Page<MedicalAppointment> findAllByElderProfile_IdAndAppointmentAtBetween(UUID elderProfileId, Instant from, Instant to,
                                                                             Pageable pageable);

    @EntityGraph(attributePaths = {"elderProfile", "createdBy"})
    Page<MedicalAppointment> findAllByElderProfile_IdAndStatusAndAppointmentAtBetween(UUID elderProfileId,
                                                                                      MedicalAppointmentStatus status,
                                                                                      Instant from, Instant to,
                                                                                      Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"elderProfile", "createdBy"})
    Optional<MedicalAppointment> findOneByAppointmentId(UUID appointmentId);
}
