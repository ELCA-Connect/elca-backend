package com.elca.elcaconnect.elderprofile.mapper;

import com.elca.elcaconnect.elderprofile.dto.request.CreateElderProfileRequest;
import com.elca.elcaconnect.elderprofile.dto.request.UpdateElderProfileRequest;
import com.elca.elcaconnect.elderprofile.dto.response.ElderProfileMemberResponse;
import com.elca.elcaconnect.elderprofile.dto.response.ElderProfileResponse;
import com.elca.elcaconnect.elderprofile.entity.ElderProfile;
import com.elca.elcaconnect.elderprofile.entity.ElderProfileMember;
import com.elca.elcaconnect.elderprofile.enums.ElderMemberRole;
import com.elca.elcaconnect.elderprofile.model.ElderProfileDetails;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface ElderProfileMapper {
    ElderProfileDetails toDetails(CreateElderProfileRequest request);
    ElderProfileDetails toDetails(UpdateElderProfileRequest request);

    @Mapping(target = "createdByUserId", source = "profile.createdBy.id")
    @Mapping(target = "currentUserRole", source = "currentUserRole")
    @Mapping(target = "avatarMediaFileId", source = "profile.avatarMediaFile.mediaFileId")
    @Mapping(target = "avatarUrl", source = "avatarUrl")
    ElderProfileResponse toResponse(ElderProfile profile, ElderMemberRole currentUserRole, String avatarUrl);

    @Mapping(target = "appUserId", source = "member.appUser.id")
    @Mapping(target = "email", source = "member.appUser.email")
    @Mapping(target = "firstName", source = "member.appUser.firstName")
    @Mapping(target = "lastName", source = "member.appUser.lastName")
    ElderProfileMemberResponse toMemberResponse(ElderProfileMember member);

    ElderProfileDetails toPatchDetails(UpdateElderProfileRequest request);

    default void updateEntity(UpdateElderProfileRequest request, ElderProfile elderProfile) {
        elderProfile.patch(toPatchDetails(request));
    }
}
