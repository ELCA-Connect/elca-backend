package com.elca.elcaconnect.elderprofile.service;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.elderprofile.entity.ElderProfileMember;
import com.elca.elcaconnect.elderprofile.enums.ElderMemberRole;
import com.elca.elcaconnect.elderprofile.enums.ElderMemberStatus;
import com.elca.elcaconnect.elderprofile.enums.ElderProfileStatus;
import com.elca.elcaconnect.elderprofile.error.ElderErrorCode;
import com.elca.elcaconnect.elderprofile.repository.ElderProfileMemberRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@FieldDefaults(level = AccessLevel.PRIVATE,  makeFinal = true)
public class ElderProfileAccessService {
    ElderProfileMemberRepository memberRepository;

    public ElderProfileMember requireViewAccess(UUID elderProfileId, UUID appUserId) {
        return requireActiveMembership(elderProfileId, appUserId);
    }

    public ElderProfileMember requireEditAccess(UUID elderProfileId, UUID appUserId) {
        ElderProfileMember member = requireActiveMembership(elderProfileId, appUserId);

        if (member.getMemberRole() != ElderMemberRole.OWNER
                && member.getMemberRole() != ElderMemberRole.EDITOR) {
            throw new BusinessException(ElderErrorCode.ELDER_PROFILE_EDIT_FORBIDDEN);
        }

        return member;
    }

    public ElderProfileMember requireOwnerAccess(UUID elderProfileId, UUID appUserId) {
        ElderProfileMember member = requireActiveMembership(elderProfileId, appUserId);

        if (member.getMemberRole() != ElderMemberRole.OWNER) {
            throw new BusinessException(ElderErrorCode.ELDER_PROFILE_OWNER_REQUIRED);
        }
        return member;
    }

    private ElderProfileMember requireActiveMembership(UUID elderProfileId, UUID appUserId) {
        ElderProfileMember member = memberRepository
                .findByElderProfileIdAndAppUserIdAndStatus(elderProfileId, appUserId, ElderMemberStatus.ACTIVE)
                .orElseThrow(() -> new BusinessException(ElderErrorCode.ELDER_PROFILE_NOT_FOUND));

        if (member.getElderProfile().getStatus() != ElderProfileStatus.ACTIVE) {
            throw new BusinessException(ElderErrorCode.ELDER_PROFILE_NOT_FOUND);
        }

        return member;
    }
}
