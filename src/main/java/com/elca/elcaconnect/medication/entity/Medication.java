package com.elca.elcaconnect.medication.entity;

import com.elca.elcaconnect.elderprofile.entity.ElderProfile;
import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.medication.enums.MedicationStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(
        name = "medication",
        schema = "elca",
        indexes = {
                @Index(
                        name = "idx_medication_elder_profile_status",
                        columnList = "elder_profile_id, status"
                ),
                @Index(
                        name = "idx_medication_created_by_user",
                        columnList = "created_by_user_id"
                )
        }
)
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Medication {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "medication_id", nullable = false, updatable = false)
    UUID medicationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "elder_profile_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_medication_elder_profile")
    )
    ElderProfile elderProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "created_by_user_id",
            nullable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_medication_created_by_user"))
    AppUser createdBy;

    @Column(name = "name", nullable = false, length = 200)
    String name;

    @Column(name = "strength_value", precision = 12, scale = 3)
    BigDecimal strengthValue;

    @Column(name = "strength_unit", length = 30)
    String strengthUnit;

    @Column(name = "form", length = 50)
    String form;

    @Column(name = "purpose", length = 255)
    String purpose;

    @Column(name = "instructions", columnDefinition = "TEXT")
    String instructions;

    @Column(name = "prescribed_by", length = 200)
    String prescribedBy;

    @Column(name = "notes", columnDefinition = "TEXT")
    String notes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    MedicationStatus status;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    Instant updatedAt;

    @Column(name = "archived_at")
    Instant archivedAt;
}
