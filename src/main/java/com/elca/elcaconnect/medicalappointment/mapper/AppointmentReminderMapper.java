package com.elca.elcaconnect.medicalappointment.mapper;

import com.elca.elcaconnect.medicalappointment.dto.response.AppointmentReminderResponse;
import com.elca.elcaconnect.medicalappointment.entity.AppointmentReminder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AppointmentReminderMapper {
    @Mapping(target = "offsetMinutes", source = "offsetMinutes")
    @Mapping(target = "reminderId", ignore = true)
    @Mapping(target = "appointment", ignore = true)
    @Mapping(target = "remindAt", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "triggeredAt", ignore = true)
    @Mapping(target = "cancelledAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    AppointmentReminder toEntity(Integer offsetMinutes);

    @Mapping(target = "appointmentId", source = "appointment.appointmentId")
    AppointmentReminderResponse toResponse(AppointmentReminder reminder);
}
