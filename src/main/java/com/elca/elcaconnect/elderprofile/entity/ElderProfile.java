package com.elca.elcaconnect.elderprofile.entity;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.elderprofile.enums.ElderProfileStatus;
import com.elca.elcaconnect.elderprofile.enums.IndependenceLevel;
import com.elca.elcaconnect.elderprofile.enums.MobilityLevel;
import com.elca.elcaconnect.elderprofile.error.ElderErrorCode;
import com.elca.elcaconnect.elderprofile.model.ElderProfileDetails;
import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.media.entity.MediaFile;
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
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Getter
@Entity
@Table(
        name = "elder_profile",
        schema = "elca",
        indexes = {
                @Index(
                        name = "idx_elder_profile_created_by",
                        columnList = "created_by_user_id"
                ),
                @Index(
                        name = "idx_elder_profile_status",
                        columnList = "status"
                )
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ElderProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_user_id",
            nullable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_elder_profile_created_by")
    )
    AppUser createdBy;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "avatar_media_file_id",
            foreignKey = @ForeignKey(name = "fk_elder_profile_avatar_media")
    )
    @Setter
    MediaFile avatarMediaFile;

    @Column(name = "full_name", nullable = false, length = 150)
    String fullName;

    @Column(name = "date_of_birth")
    LocalDate dateOfBirth;

    @Column(name = "gender", length = 50)
    String gender;

    @Column(name = "phone_number", length = 20)
    String phoneNumber;

    @Column(name = "address", columnDefinition = "TEXT")
    String address;

    @Column(name = "blood_type", length = 20)
    String bloodType;

    @Column(name = "height_cm", precision = 5, scale = 2)
    BigDecimal heightCm;

    @Column(name = "weight_kg", precision = 5, scale = 2)
    BigDecimal weightKg;

    @Column(name = "medical_history", columnDefinition = "TEXT")
    String medicalHistory;

    @Column(name = "chronic_conditions", columnDefinition = "TEXT")
    String chronicConditions;

    @Column(name = "allergies", columnDefinition = "TEXT")
    String allergies;

    @Enumerated(EnumType.STRING)
    @Column(name = "mobility_level", length = 30)
    MobilityLevel mobilityLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "independence_level", length = 30)
    IndependenceLevel independenceLevel;

    @Column(name = "dietary_notes", columnDefinition = "TEXT")
    String dietaryNotes;

    @Column(name = "usual_sleep_notes", columnDefinition = "TEXT")
    String usualSleepNotes;

    @Column(name = "care_requirements", columnDefinition = "TEXT")
    String careRequirements;

    @Column(name = "behavior_notes", columnDefinition = "TEXT")
    String behaviorNotes;

    @Column(name = "emergency_contact_name", length = 150)
    String emergencyContactName;

    @Column(name = "emergency_contact_phone", length = 20)
    String emergencyContactPhone;

    @Column(name = "emergency_contact_relationship", length = 50)
    String emergencyContactRelationship;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    ElderProfileStatus status;

    @Version
    @Column(name = "version", nullable = false)
    Long version;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    Instant updatedAt;

    public static ElderProfile create(AppUser createdBy, ElderProfileDetails details) {
        Objects.requireNonNull(createdBy, "createdBy must not be null");
        Objects.requireNonNull(details, "details must not be null");
        Objects.requireNonNull(details.fullName(), "fullName must not be null");

        ElderProfile profile = new ElderProfile();
        profile.createdBy = createdBy;
        profile.status = ElderProfileStatus.ACTIVE;
        profile.applyDetails(details);

        return profile;
    }

    public void patch(ElderProfileDetails details) {
        Objects.requireNonNull(details, "details must not be null");

        ensureActive();

        if (details.fullName() != null) {
            String normalizedFullName =
                    trimToNull(details.fullName());

            if (normalizedFullName == null) {
                throw new BusinessException(
                        ElderErrorCode.ELDER_FULL_NAME_REQUIRED
                );
            }

            this.fullName = normalizedFullName;
        }

        if (details.dateOfBirth() != null) {
            this.dateOfBirth = details.dateOfBirth();
        }

        if (details.gender() != null) {
            this.gender = trimToNull(details.gender());
        }

        if (details.phoneNumber() != null) {
            this.phoneNumber =
                    trimToNull(details.phoneNumber());
        }

        if (details.address() != null) {
            this.address = trimToNull(details.address());
        }

        if (details.bloodType() != null) {
            this.bloodType =
                    trimToNull(details.bloodType());
        }

        if (details.heightCm() != null) {
            this.heightCm = details.heightCm();
        }

        if (details.weightKg() != null) {
            this.weightKg = details.weightKg();
        }

        if (details.medicalHistory() != null) {
            this.medicalHistory =
                    trimToNull(details.medicalHistory());
        }

        if (details.chronicConditions() != null) {
            this.chronicConditions =
                    trimToNull(details.chronicConditions());
        }

        if (details.allergies() != null) {
            this.allergies =
                    trimToNull(details.allergies());
        }

        if (details.mobilityLevel() != null) {
            this.mobilityLevel =
                    details.mobilityLevel();
        }

        if (details.independenceLevel() != null) {
            this.independenceLevel =
                    details.independenceLevel();
        }

        if (details.dietaryNotes() != null) {
            this.dietaryNotes =
                    trimToNull(details.dietaryNotes());
        }

        if (details.usualSleepNotes() != null) {
            this.usualSleepNotes =
                    trimToNull(details.usualSleepNotes());
        }

        if (details.careRequirements() != null) {
            this.careRequirements =
                    trimToNull(details.careRequirements());
        }

        if (details.behaviorNotes() != null) {
            this.behaviorNotes =
                    trimToNull(details.behaviorNotes());
        }

        if (details.emergencyContactName() != null) {
            this.emergencyContactName =
                    trimToNull(details.emergencyContactName());
        }

        if (details.emergencyContactPhone() != null) {
            this.emergencyContactPhone =
                    trimToNull(details.emergencyContactPhone());
        }

        if (details.emergencyContactRelationship() != null) {
            this.emergencyContactRelationship =
                    trimToNull(details.emergencyContactRelationship());
        }
    }

    public void archive() {
        ensureActive();
        this.status = ElderProfileStatus.ARCHIVED;
    }

    private void applyDetails(ElderProfileDetails details) {
        this.fullName = details.fullName().trim();
        this.dateOfBirth = details.dateOfBirth();
        this.gender = trimToNull(details.gender());
        this.phoneNumber = trimToNull(details.phoneNumber());
        this.address = trimToNull(details.address());
        this.bloodType = trimToNull(details.bloodType());
        this.heightCm = details.heightCm();
        this.weightKg = details.weightKg();
        this.medicalHistory = trimToNull(details.medicalHistory());
        this.chronicConditions = trimToNull(details.chronicConditions());
        this.allergies = trimToNull(details.allergies());
        this.mobilityLevel = details.mobilityLevel();
        this.independenceLevel = details.independenceLevel();
        this.dietaryNotes = trimToNull(details.dietaryNotes());
        this.usualSleepNotes = trimToNull(details.usualSleepNotes());
        this.careRequirements = trimToNull(details.careRequirements());
        this.behaviorNotes = trimToNull(details.behaviorNotes());
        this.emergencyContactName = trimToNull(details.emergencyContactName());
        this.emergencyContactPhone = trimToNull(details.emergencyContactPhone());
        this.emergencyContactRelationship = trimToNull(details.emergencyContactRelationship());
    }

    private void ensureActive() {
        if (status != ElderProfileStatus.ACTIVE) {
            throw new BusinessException(ElderErrorCode.ELDER_PROFILE_ARCHIVED);
        }
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
