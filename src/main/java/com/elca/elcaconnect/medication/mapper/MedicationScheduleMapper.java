package com.elca.elcaconnect.medication.mapper;

import com.elca.elcaconnect.medication.dto.request.MedicationScheduleCreationRequest;
import com.elca.elcaconnect.medication.dto.request.MedicationScheduleUpdateRequest;
import com.elca.elcaconnect.medication.dto.response.MedicationScheduleResponse;
import com.elca.elcaconnect.medication.entity.MedicationSchedule;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface MedicationScheduleMapper {
    @Mapping(target = "scheduleId", ignore = true)
    @Mapping(target = "medication", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "daysOfWeek", ignore = true)
    @Mapping(target = "zoneId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "archivedAt", ignore = true)
    MedicationSchedule toEntity(MedicationScheduleCreationRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "scheduleId", ignore = true)
    @Mapping(target = "medication", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "daysOfWeek", ignore = true)
    @Mapping(target = "endDate", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "archivedAt", ignore = true)
    void updateEntity(MedicationScheduleUpdateRequest request, @MappingTarget MedicationSchedule schedule);

    @Mapping(target = "medicationId", source = "medication.medicationId")
    @Mapping(target = "medicationName", source = "medication.name")
    @Mapping(target = "createdByUserId", source = "createdBy.id")
    MedicationScheduleResponse toResponse(MedicationSchedule schedule);
}
