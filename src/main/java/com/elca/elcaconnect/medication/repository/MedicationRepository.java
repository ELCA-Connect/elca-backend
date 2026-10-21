package com.elca.elcaconnect.medication.repository;

import com.elca.elcaconnect.medication.enums.MedicationStatus;
import com.elca.elcaconnect.medication.entity.Medication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface MedicationRepository extends JpaRepository<Medication, UUID> {
    Optional<Medication> findByMedicationIdAndElderProfile_Id(UUID medicationId, UUID elderProfileId);

    @Query("""
            SELECT medication
            FROM Medication medication
            WHERE medication.elderProfile.id = :elderProfileId
              AND (
                    :status IS NULL
                    OR medication.status = :status
              )
            ORDER BY medication.createdAt DESC
            """)
    Page<Medication> findAllByElderProfileAndOptionalStatus(@Param("elderProfileId") UUID elderProfileId,
                                                            @Param("status") MedicationStatus status, Pageable pageable);
}
