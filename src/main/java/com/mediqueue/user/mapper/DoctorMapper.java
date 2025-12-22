package com.mediqueue.user.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.mediqueue.user.dto.CreateDoctorRequest;
import com.mediqueue.user.dto.DoctorDto;
import com.mediqueue.user.dto.UpdateDoctorRequest;
import com.mediqueue.user.entity.Doctor;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface DoctorMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "phone", source = "user.phone")
    @Mapping(target = "fullName", expression = "java(doctor.getFullName())")
    @Mapping(target = "clinic", source = "clinic")
    DoctorDto toDto(Doctor doctor);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "city", source = "city")
    DoctorDto.ClinicSummary toClinicSummary(com.mediqueue.clinic.entity.Clinic clinic);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "clinic", ignore = true)
    @Mapping(target = "photoUrl", ignore = true)
    @Mapping(target = "isAcceptingPatients", constant = "true")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Doctor toEntity(CreateDoctorRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "clinic", ignore = true)
    @Mapping(target = "licenseNumber", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(UpdateDoctorRequest request, @MappingTarget Doctor doctor);

}
