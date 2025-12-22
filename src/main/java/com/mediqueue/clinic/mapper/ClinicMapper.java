package com.mediqueue.clinic.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.mediqueue.clinic.dto.ClinicDto;
import com.mediqueue.clinic.dto.CreateClinicRequest;
import com.mediqueue.clinic.dto.UpdateClinicRequest;
import com.mediqueue.clinic.entity.Clinic;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ClinicMapper {

    @Mapping(target = "doctorCount", ignore = true)
    ClinicDto toDto(Clinic clinic);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "logoUrl", ignore = true)
    @Mapping(target = "settings", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Clinic toEntity(CreateClinicRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "settings", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(UpdateClinicRequest request, @MappingTarget Clinic clinic);

}
