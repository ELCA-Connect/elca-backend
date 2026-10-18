package com.elca.elcaconnect.medication.mapper;

import com.elca.elcaconnect.medication.dto.request.MedicationCreationRequest;
import com.elca.elcaconnect.medication.dto.request.MedicationUpdateRequest;
import com.elca.elcaconnect.medication.dto.response.MedicationResponse;
import com.elca.elcaconnect.medication.entity.Medication;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface MedicationMapper {
    @Mapping(target = "medicationId", ignore = true)
    @Mapping(target = "elderProfile", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "archivedAt", ignore = true)
    Medication toEntity(MedicationCreationRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "medicationId", ignore = true)
    @Mapping(target = "elderProfile", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "archivedAt", ignore = true)
    void updateEntity(MedicationUpdateRequest request, @MappingTarget Medication medication);


    @Mapping(target = "elderProfileId", source = "elderProfile.id")
    @Mapping(target = "createdByUserId", source = "createdBy.id")
    MedicationResponse toResponse(Medication medication);
}
