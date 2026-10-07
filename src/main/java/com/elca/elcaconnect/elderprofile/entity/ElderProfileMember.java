package com.elca.elcaconnect.elderprofile.entity;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.elderprofile.enums.ElderMemberRole;
import com.elca.elcaconnect.elderprofile.enums.ElderMemberStatus;
import com.elca.elcaconnect.elderprofile.error.ElderErrorCode;
import com.elca.elcaconnect.identity.entity.AppUser;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
@Entity
@Table(
        name = "elder_profile_member",
        schema = "elca",
        uniqueConstraints = {@UniqueConstraint(name = "uk_elder_profile_member",
                        columnNames = {"elder_profile_id", "app_user_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_elder_member_user_status",
                        columnList = "app_user_id,status"
                ),
                @Index(
                        name = "idx_elder_member_profile_status",
                        columnList = "elder_profile_id,status"
                )
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ElderProfileMember {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "elder_profile_id",
            nullable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_elder_member_profile")
    )
    ElderProfile elderProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "app_user_id",
            nullable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_elder_member_user")
    )
    AppUser appUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "added_by_user_id",
            foreignKey = @ForeignKey(name = "fk_elder_member_added_by")
    )
    AppUser addedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "member_role", nullable = false, length = 20)
    ElderMemberRole memberRole;

    @Column(name = "relationship_type", length = 50)
    String relationshipType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    ElderMemberStatus status;

    @Column(name = "revoked_at")
    Instant revokedAt;

    @Version
    @Column(name = "version", nullable = false)
    Long version;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    Instant updatedAt;

    public static ElderProfileMember createOwner(ElderProfile elderProfile, AppUser owner, String relationshipType) {
        Objects.requireNonNull(elderProfile);
        Objects.requireNonNull(owner);

        ElderProfileMember member = new ElderProfileMember();

        member.elderProfile = elderProfile;
        member.appUser = owner;
        member.addedBy = owner;
        member.memberRole = ElderMemberRole.OWNER;
        member.relationshipType = trimToNull(relationshipType);
        member.status = ElderMemberStatus.ACTIVE;

        return member;
    }

    public static ElderProfileMember createSharedMember(ElderProfile elderProfile, AppUser appUser,
                                                        AppUser addedBy, ElderMemberRole memberRole, String relationshipType) {

        Objects.requireNonNull(elderProfile);
        Objects.requireNonNull(appUser);
        Objects.requireNonNull(addedBy);
        Objects.requireNonNull(memberRole);

        if (memberRole == ElderMemberRole.OWNER) {
            throw new BusinessException(ElderErrorCode.ELDER_OWNER_ROLE_NOT_ASSIGNABLE);
        }

        ElderProfileMember member = new ElderProfileMember();

        member.elderProfile = elderProfile;
        member.appUser = appUser;
        member.addedBy = addedBy;
        member.memberRole = memberRole;
        member.relationshipType = trimToNull(relationshipType);
        member.status = ElderMemberStatus.ACTIVE;

        return member;
    }

    public void updateAccess(ElderMemberRole memberRole, String relationshipType) {
        if (this.memberRole == ElderMemberRole.OWNER) {
            throw new BusinessException(
                    ElderErrorCode.ELDER_OWNER_ACCESS_IMMUTABLE);
        }

        if (memberRole == ElderMemberRole.OWNER) {
            throw new BusinessException(ElderErrorCode.ELDER_OWNER_ROLE_NOT_ASSIGNABLE);
        }

        ensureActive();

        this.memberRole = memberRole;
        this.relationshipType = trimToNull(relationshipType);
    }

    public void revoke() {
        if (memberRole == ElderMemberRole.OWNER) {
            throw new BusinessException(
                    ElderErrorCode.ELDER_OWNER_CANNOT_BE_REVOKED);
        }

        ensureActive();

        this.status = ElderMemberStatus.REVOKED;
        this.revokedAt = Instant.now();
    }

    public void reactivate(ElderMemberRole memberRole, String relationshipType, AppUser addedBy) {
        if (memberRole == ElderMemberRole.OWNER) {
            throw new BusinessException(ElderErrorCode.ELDER_OWNER_ROLE_NOT_ASSIGNABLE);
        }

        this.memberRole = memberRole;
        this.relationshipType = trimToNull(relationshipType);
        this.addedBy = addedBy;
        this.status = ElderMemberStatus.ACTIVE;
        this.revokedAt = null;
    }

    private void ensureActive() {
        if (status != ElderMemberStatus.ACTIVE) {
            throw new BusinessException(ElderErrorCode.ELDER_MEMBER_INACTIVE);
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
