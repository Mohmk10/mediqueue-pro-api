package com.mediqueue.queue.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.mediqueue.queue.dto.QueueEntryDto;
import com.mediqueue.queue.entity.QueueEntry;
import com.mediqueue.user.entity.Patient;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface QueueMapper {

    @Mapping(target = "appointmentId", source = "appointment.id")
    @Mapping(target = "doctorId", source = "doctor.id")
    @Mapping(target = "doctorName", expression = "java(entry.getDoctor().getFullName())")
    @Mapping(target = "patient", source = "appointment.patient", qualifiedByName = "toPatientInfo")
    @Mapping(target = "appointmentReason", source = "appointment.reason")
    @Mapping(target = "patientsAhead", ignore = true)
    QueueEntryDto toDto(QueueEntry entry);

    @Named("toPatientInfo")
    default QueueEntryDto.PatientInfo toPatientInfo(Patient patient) {
        if (patient == null) return null;
        
        String initials = "";
        if (patient.getFirstName() != null && !patient.getFirstName().isEmpty()) {
            initials += patient.getFirstName().charAt(0);
        }
        if (patient.getLastName() != null && !patient.getLastName().isEmpty()) {
            initials += patient.getLastName().charAt(0);
        }
        
        return QueueEntryDto.PatientInfo.builder()
                .id(patient.getId())
                .fullName(patient.getFullName())
                .initials(initials.toUpperCase())
                .build();
    }

}
