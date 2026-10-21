package com.elca.elcaconnect.notification.mapper;

import com.elca.elcaconnect.notification.dto.request.PushSubscriptionRegisterRequest;
import com.elca.elcaconnect.notification.dto.response.PushSubscriptionResponse;
import com.elca.elcaconnect.notification.entity.PushSubscription;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PushSubscriptionMapper {
    @Mapping(target = "subscriptionId", ignore = true)
    @Mapping(target = "appUser", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "lastSeenAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    PushSubscription toEntity(PushSubscriptionRegisterRequest request);

    @Mapping(target = "subscriptionId", ignore = true)
    @Mapping(target = "appUser", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "lastSeenAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(PushSubscriptionRegisterRequest request, @MappingTarget PushSubscription subscription);

    @Mapping(target = "appUserId", source = "appUser.id")
    PushSubscriptionResponse toResponse(PushSubscription subscription);
}
