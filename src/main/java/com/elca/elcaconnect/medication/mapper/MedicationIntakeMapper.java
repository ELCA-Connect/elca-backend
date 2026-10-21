package com.elca.elcaconnect.medication.mapper;

import com.elca.elcaconnect.medication.dto.response.MedicationIntakeResponse;
import com.elca.elcaconnect.medication.entity.MedicationIntake;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface MedicationIntakeMapper {
    @Mapping(target = "scheduleId", source = "schedule.scheduleId")
    @Mapping(target = "medicationId", source = "schedule.medication.medicationId")
    @Mapping(target = "medicationName", source = "schedule.medication.name")
    @Mapping(target = "elderProfileId", source = "schedule.medication.elderProfile.id")
    @Mapping(target = "resolvedByUserId", source = "resolvedBy.id")
    MedicationIntakeResponse toResponse(MedicationIntake intake);
}
