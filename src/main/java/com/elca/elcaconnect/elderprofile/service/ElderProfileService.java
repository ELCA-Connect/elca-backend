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
import com.elca.elcaconnect.media.entity.MediaFile;
import com.elca.elcaconnect.media.enums.MediaStatus;
import com.elca.elcaconnect.media.service.MediaFileService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ElderProfileService {
    ElderProfileRepository elderProfileRepository;
    ElderProfileMemberRepository memberRepository;
    ElderProfileAccessService accessService;
    CurrentAppUserProvider currentAppUserProvider;
    ElderProfileMapper elderProfileMapper;
    MediaFileService mediaFileService;

    @Transactional
    public ElderProfileResponse create(CreateElderProfileRequest request, MultipartFile avatar) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();

        ElderProfile elderProfile = ElderProfile.create(currentUser, elderProfileMapper.toDetails(request));
        elderProfileRepository.saveAndFlush(elderProfile);

        ElderProfileMember owner = ElderProfileMember.createOwner(elderProfile, currentUser,
                request.getCreatorRelationshipType());

        memberRepository.save(owner);

        if (avatar != null) {
            MediaFile avatarMedia = mediaFileService.uploadElderAvatar(elderProfile.getId(), avatar);
            elderProfile.setAvatarMediaFile(avatarMedia);
        }

        elderProfileRepository.saveAndFlush(elderProfile);
        memberRepository.flush();

        return toResponse(elderProfile, ElderMemberRole.OWNER);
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
                .map(member -> toResponse(member.getElderProfile(), member.getMemberRole()))
                .toList();
    }

    @Transactional(readOnly = true)
    public ElderProfileResponse getById(UUID elderProfileId) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();
        ElderProfileMember membership = accessService.requireViewAccess(elderProfileId, currentUser.getId());

        return toResponse(membership.getElderProfile(), membership.getMemberRole());
    }

    @Transactional
    public ElderProfileResponse update(UUID elderProfileId, UpdateElderProfileRequest request, MultipartFile avatar) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();

        ElderProfileMember membership = accessService.requireEditAccess(elderProfileId, currentUser.getId());
        ElderProfile elderProfile = membership.getElderProfile();

        validateVersion(request.getVersion(), elderProfile.getVersion());

        if (!request.hasChanges() && avatar == null) {
            throw new BusinessException(
                    ElderErrorCode.ELDER_PROFILE_NO_CHANGES
            );
        }

        MediaFile previousAvatar = elderProfile.getAvatarMediaFile();

        if (request.hasChanges()) {
            elderProfileMapper.updateEntity(request, elderProfile);
        }

        if (avatar != null) {
            MediaFile newAvatar = mediaFileService.uploadElderAvatar(elderProfileId, avatar);
            elderProfile.setAvatarMediaFile(newAvatar);
        }

        try {
            elderProfileRepository.saveAndFlush(elderProfile);
        } catch (OptimisticLockingFailureException exception) {
            throw new BusinessException(ElderErrorCode.ELDER_PROFILE_VERSION_CONFLICT);
        }

        if (avatar != null && previousAvatar != null) {
            deleteMediaAfterCommit(previousAvatar.getMediaFileId());
        }

        return toResponse(elderProfile, membership.getMemberRole());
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

    private ElderProfileResponse toResponse(ElderProfile elderProfile, ElderMemberRole memberRole) {
        MediaFile avatarMedia = elderProfile.getAvatarMediaFile();
        String avatarUrl = null;

        if (avatarMedia != null && avatarMedia.getStatus() == MediaStatus.ACTIVE) {

            avatarUrl = mediaFileService.createReadUrl(avatarMedia.getMediaFileId());
        }

        return elderProfileMapper.toResponse(elderProfile, memberRole, avatarUrl);
    }

    private void validateVersion(Long expectedVersion, Long actualVersion) {
        if (!Objects.equals(expectedVersion, actualVersion)) {
            throw new BusinessException(ElderErrorCode.ELDER_PROFILE_VERSION_CONFLICT);
        }
    }

    private void deleteMediaAfterCommit(UUID mediaFileId) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            mediaFileService.delete(mediaFileId);
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        try {
                            mediaFileService.delete(mediaFileId);
                        } catch (Exception exception) {
                            log.error("Failed to delete previous elder avatar. mediaFileId={}", mediaFileId, exception);
                        }
                    }
                }
        );
    }
}
