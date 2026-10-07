package com.elca.elcaconnect.elderprofile.service;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.elderprofile.dto.request.CreateElderProfileRequest;
import com.elca.elcaconnect.elderprofile.dto.request.UpdateElderProfileRequest;
import com.elca.elcaconnect.elderprofile.dto.response.ElderProfileResponse;
import com.elca.elcaconnect.elderprofile.entity.ElderProfile;
import com.elca.elcaconnect.elderprofile.entity.ElderProfileMember;
import com.elca.elcaconnect.elderprofile.enums.ElderMemberRole;
import com.elca.elcaconnect.elderprofile.enums.ElderMemberStatus;
import com.elca.elcaconnect.elderprofile.enums.ElderProfileStatus;
import com.elca.elcaconnect.elderprofile.error.ElderErrorCode;
import com.elca.elcaconnect.elderprofile.mapper.ElderProfileMapper;
import com.elca.elcaconnect.elderprofile.repository.ElderProfileMemberRepository;
import com.elca.elcaconnect.elderprofile.repository.ElderProfileRepository;
import com.elca.elcaconnect.identity.currentuser.CurrentAppUserProvider;
import com.elca.elcaconnect.identity.entity.AppUser;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ElderProfileService {
    ElderProfileRepository elderProfileRepository;
    ElderProfileMemberRepository memberRepository;
    ElderProfileAccessService accessService;
    CurrentAppUserProvider currentAppUserProvider;
    ElderProfileMapper elderProfileMapper;

    @Transactional
    public ElderProfileResponse create(CreateElderProfileRequest request) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();

        ElderProfile elderProfile = ElderProfile.create(currentUser, elderProfileMapper.toDetails(request));
        elderProfileRepository.save(elderProfile);

        ElderProfileMember owner = ElderProfileMember.createOwner(elderProfile, currentUser,
                request.getCreatorRelationshipType());

        memberRepository.saveAndFlush(owner);
        return elderProfileMapper.toResponse(elderProfile, ElderMemberRole.OWNER);
    }

    @Transactional(readOnly = true)
    public List<ElderProfileResponse> getMyProfiles() {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();

        return memberRepository
                .findAllAccessibleProfiles(
                        currentUser.getId(),
                        ElderMemberStatus.ACTIVE,
                        ElderProfileStatus.ACTIVE)
                .stream()
                .map(member -> elderProfileMapper.toResponse(
                        member.getElderProfile(),
                        member.getMemberRole()))
                .toList();
    }

    @Transactional(readOnly = true)
    public ElderProfileResponse getById(UUID elderProfileId) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();
        ElderProfileMember membership = accessService.requireViewAccess(elderProfileId, currentUser.getId());

        return elderProfileMapper.toResponse(membership.getElderProfile(), membership.getMemberRole());
    }

    @Transactional
    public ElderProfileResponse update(UUID elderProfileId, UpdateElderProfileRequest request) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();

        ElderProfileMember membership = accessService.requireEditAccess(elderProfileId, currentUser.getId());
        ElderProfile elderProfile = membership.getElderProfile();

        validateVersion(request.getVersion(), elderProfile.getVersion());

        if (!request.hasChanges()) {
            throw new BusinessException(ElderErrorCode.ELDER_PROFILE_NO_CHANGES);
        }

        elderProfileMapper.updateEntity(request, elderProfile);

        try {
            elderProfileRepository.saveAndFlush(elderProfile);
        } catch (OptimisticLockingFailureException exception) {
            throw new BusinessException(ElderErrorCode.ELDER_PROFILE_VERSION_CONFLICT);
        }

        return elderProfileMapper.toResponse(elderProfile, membership.getMemberRole());
    }

    @Transactional
    public void archive(UUID elderProfileId, Long expectedVersion) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();

        ElderProfileMember membership = accessService.requireOwnerAccess(elderProfileId, currentUser.getId());
        ElderProfile elderProfile = membership.getElderProfile();

        validateVersion(expectedVersion, elderProfile.getVersion());
        elderProfile.archive();

        try {
            elderProfileRepository.saveAndFlush(elderProfile);
        } catch (OptimisticLockingFailureException exception) {
            throw new BusinessException(ElderErrorCode.ELDER_PROFILE_VERSION_CONFLICT);
        }
    }

    private void validateVersion(Long expectedVersion, Long actualVersion) {
        if (!Objects.equals(expectedVersion, actualVersion)) {
            throw new BusinessException(ElderErrorCode.ELDER_PROFILE_VERSION_CONFLICT);
        }
    }
}
