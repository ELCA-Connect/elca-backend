package com.elca.elcaconnect.elderprofile.repository;

import com.elca.elcaconnect.elderprofile.entity.ElderProfileMember;
import com.elca.elcaconnect.elderprofile.enums.ElderMemberStatus;
import com.elca.elcaconnect.elderprofile.enums.ElderProfileStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ElderProfileMemberRepository extends JpaRepository<ElderProfileMember, UUID> {

    Optional<ElderProfileMember> findByElderProfileIdAndAppUserIdAndStatus(UUID elderProfileId, UUID appUserId,
                                                                           ElderMemberStatus status);

    Optional<ElderProfileMember> findByElderProfileIdAndAppUserId(UUID elderProfileId, UUID appUserId);

    @Query("""
            SELECT member
            FROM ElderProfileMember member
            JOIN FETCH member.elderProfile profile
            JOIN FETCH profile.createdBy
            WHERE member.appUser.id = :appUserId
              AND member.status = :memberStatus
              AND profile.status = :profileStatus
            ORDER BY profile.updatedAt DESC
            """)
    List<ElderProfileMember> findAllAccessibleProfiles(
            @Param("appUserId") UUID appUserId,
            @Param("memberStatus") ElderMemberStatus memberStatus,
            @Param("profileStatus") ElderProfileStatus profileStatus
    );

    boolean existsByElderProfileIdAndAppUserId(UUID elderProfileId, UUID appUserId);

    Optional<ElderProfileMember> findByIdAndElderProfileId(UUID memberId, UUID elderProfileId);

    @EntityGraph(attributePaths = {"appUser", "addedBy"})
    List<ElderProfileMember> findAllByElderProfileIdAndStatusOrderByCreatedAtAsc(UUID elderProfileId, ElderMemberStatus status);

    @EntityGraph(attributePaths = "appUser")
    List<ElderProfileMember> findAllByElderProfileIdAndStatus(UUID elderProfileId, ElderMemberStatus status);
}
