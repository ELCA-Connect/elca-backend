package com.elca.elcaconnect.medicalappointment.mapper;

import com.elca.elcaconnect.medicalappointment.dto.request.MedicalAppointmentCreationRequest;
import com.elca.elcaconnect.medicalappointment.dto.request.MedicalAppointmentUpdateRequest;
import com.elca.elcaconnect.medicalappointment.dto.response.MedicalAppointmentResponse;
import com.elca.elcaconnect.medicalappointment.entity.MedicalAppointment;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface MedicalAppointmentMapper {
    @Mapping(target = "appointmentId", ignore = true)
    @Mapping(target = "elderProfile", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "completedAt", ignore = true)
    @Mapping(target = "cancelledAt", ignore = true)
    @Mapping(target = "cancellationReason", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    MedicalAppointment toEntity(MedicalAppointmentCreationRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)

    @Mapping(target = "appointmentId", ignore = true)
    @Mapping(target = "elderProfile", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "completedAt", ignore = true)
    @Mapping(target = "cancelledAt", ignore = true)
    @Mapping(target = "cancellationReason", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(MedicalAppointmentUpdateRequest request, @MappingTarget MedicalAppointment appointment);

    @Mapping(target = "elderProfileId", source = "elderProfile.id")
    @Mapping(target = "createdByUserId", source = "createdBy.id")
    MedicalAppointmentResponse toResponse(MedicalAppointment appointment);
}
