package com.elca.elcaconnect.elderprofile.service;

import com.elca.elcaconnect.common.exception.BusinessException;
import com.elca.elcaconnect.elderprofile.dto.request.AddElderProfileMemberRequest;
import com.elca.elcaconnect.elderprofile.dto.request.UpdateElderProfileMemberRequest;
import com.elca.elcaconnect.elderprofile.dto.response.ElderProfileMemberResponse;
import com.elca.elcaconnect.elderprofile.entity.ElderProfile;
import com.elca.elcaconnect.elderprofile.entity.ElderProfileMember;
import com.elca.elcaconnect.elderprofile.enums.ElderMemberStatus;
import com.elca.elcaconnect.elderprofile.error.ElderErrorCode;
import com.elca.elcaconnect.elderprofile.mapper.ElderProfileMapper;
import com.elca.elcaconnect.elderprofile.repository.ElderProfileMemberRepository;
import com.elca.elcaconnect.identity.currentuser.CurrentAppUserProvider;
import com.elca.elcaconnect.identity.entity.AppUser;
import com.elca.elcaconnect.identity.entity.AppUserStatus;
import com.elca.elcaconnect.identity.repository.AppUserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ElderProfileMemberService {
    ElderProfileMemberRepository memberRepository;
    AppUserRepository appUserRepository;
    ElderProfileAccessService accessService;
    CurrentAppUserProvider currentAppUserProvider;
    ElderProfileMapper elderProfileMapper;

    @Transactional(readOnly = true)
    public List<ElderProfileMemberResponse> getMembers(UUID elderProfileId) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();

        accessService.requireOwnerAccess(elderProfileId, currentUser.getId());

        return memberRepository
                .findAllByElderProfileIdAndStatusOrderByCreatedAtAsc(elderProfileId, ElderMemberStatus.ACTIVE)
                .stream()
                .map(elderProfileMapper::toMemberResponse)
                .toList();
    }

    @Transactional
    public ElderProfileMemberResponse addMember(UUID elderProfileId, AddElderProfileMemberRequest request) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();

        ElderProfileMember ownerMembership = accessService.requireOwnerAccess(elderProfileId, currentUser.getId());

        AppUser targetUser = appUserRepository
                .findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new BusinessException(ElderErrorCode.ELDER_MEMBER_USER_NOT_FOUND));

        if (targetUser.getStatus() != AppUserStatus.ACTIVE) {
            throw new BusinessException(ElderErrorCode.ELDER_MEMBER_USER_UNAVAILABLE);
        }

        ElderProfile elderProfile = ownerMembership.getElderProfile();

        ElderProfileMember member = memberRepository
                .findByElderProfileIdAndAppUserId(elderProfileId, targetUser.getId())
                .map(existingMember -> reactivateMember(existingMember, request, currentUser))
                .orElseGet(() -> ElderProfileMember.createSharedMember(
                                elderProfile,
                                targetUser,
                                currentUser,
                                request.getMemberRole(),
                                request.getRelationshipType()));

        try {
            ElderProfileMember savedMember = memberRepository.saveAndFlush(member);
            return elderProfileMapper.toMemberResponse(savedMember);

        } catch (DataIntegrityViolationException exception) {
            throw new BusinessException(
                    ElderErrorCode.ELDER_MEMBER_ALREADY_EXISTS
            );
        }
    }

    @Transactional
    public ElderProfileMemberResponse updateMember(UUID elderProfileId, UUID memberId, UpdateElderProfileMemberRequest request) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();
        accessService.requireOwnerAccess(elderProfileId, currentUser.getId());

        ElderProfileMember member = findMember(elderProfileId, memberId);

        validateVersion(request.getVersion(), member.getVersion());

        member.updateAccess(request.getMemberRole(), request.getRelationshipType());

        try {
            ElderProfileMember savedMember = memberRepository.saveAndFlush(member);

            return elderProfileMapper.toMemberResponse(savedMember);

        } catch (OptimisticLockingFailureException exception) {
            throw new BusinessException(ElderErrorCode.ELDER_MEMBER_VERSION_CONFLICT);
        }
    }

    @Transactional
    public void revokeMember(UUID elderProfileId, UUID memberId, Long expectedVersion) {
        AppUser currentUser = currentAppUserProvider.requireCurrentAppUser();
        accessService.requireOwnerAccess(elderProfileId, currentUser.getId());

        ElderProfileMember member = findMember(elderProfileId, memberId);

        validateVersion(expectedVersion, member.getVersion());
        member.revoke();

        try {
            memberRepository.saveAndFlush(member);

        } catch (OptimisticLockingFailureException exception) {
            throw new BusinessException(ElderErrorCode.ELDER_MEMBER_VERSION_CONFLICT);
        }
    }

    private ElderProfileMember reactivateMember(ElderProfileMember existingMember, AddElderProfileMemberRequest request,
                                                AppUser addedBy) {
        if (existingMember.getStatus() == ElderMemberStatus.ACTIVE) {
            throw new BusinessException(ElderErrorCode.ELDER_MEMBER_ALREADY_EXISTS);
        }

        existingMember.reactivate(request.getMemberRole(), request.getRelationshipType(), addedBy);
        return existingMember;
    }

    private ElderProfileMember findMember(UUID elderProfileId, UUID memberId) {
        return memberRepository
                .findByIdAndElderProfileId(memberId, elderProfileId)
                .orElseThrow(() -> new BusinessException(ElderErrorCode.ELDER_MEMBER_NOT_FOUND));
    }

    private void validateVersion(Long expectedVersion, Long actualVersion) {
        if (!Objects.equals(expectedVersion, actualVersion)) {
            throw new BusinessException(ElderErrorCode.ELDER_MEMBER_VERSION_CONFLICT);
        }
    }
}
