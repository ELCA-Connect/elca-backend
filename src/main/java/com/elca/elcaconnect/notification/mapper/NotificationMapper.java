package com.elca.elcaconnect.notification.mapper;

import com.elca.elcaconnect.notification.dto.response.NotificationResponse;
import com.elca.elcaconnect.notification.entity.NotificationDelivery;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface NotificationMapper {
    @Mapping(target = "notificationId", source = "notification.notificationId")
    @Mapping(target = "elderProfileId", source = "notification.elderProfile.id")
    @Mapping(target = "elderProfileName", source = "notification.elderProfile.fullName")
    @Mapping(target = "type", source = "notification.type")
    @Mapping(target = "severity", source = "notification.severity")
    @Mapping(target = "sourceType", source = "notification.sourceType")
    @Mapping(target = "sourceId", source = "notification.sourceId")
    @Mapping(target = "title", source = "notification.title")
    @Mapping(target = "body", source = "notification.body")
    @Mapping(target = "data", source = "notification.data")
    @Mapping(target = "occurredAt", source = "notification.occurredAt")
    @Mapping(target = "createdAt", source = "notification.createdAt")
    @Mapping(target = "read", expression = "java(delivery.getReadAt() != null)")
    NotificationResponse toResponse(NotificationDelivery delivery);
}
