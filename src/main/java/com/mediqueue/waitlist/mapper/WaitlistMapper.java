package com.mediqueue.waitlist.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.mediqueue.waitlist.dto.CreateWaitlistRequest;
import com.mediqueue.waitlist.dto.WaitlistEntryDto;
import com.mediqueue.waitlist.entity.WaitlistEntry;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface WaitlistMapper {

    @Mapping(target = "patientId", source = "patient.id")
    @Mapping(target = "patientName", expression = "java(entry.getPatient().getFullName())")
    @Mapping(target = "doctorId", source = "doctor.id")
    @Mapping(target = "doctorName", expression = "java(entry.getDoctor().getFullName())")
    @Mapping(target = "assignedAppointmentId", source = "assignedAppointment.id")
    WaitlistEntryDto toDto(WaitlistEntry entry);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "patient", ignore = true)
    @Mapping(target = "doctor", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "notifiedAt", ignore = true)
    @Mapping(target = "responseDeadline", ignore = true)
    @Mapping(target = "assignedAppointment", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    WaitlistEntry toEntity(CreateWaitlistRequest request);

}
