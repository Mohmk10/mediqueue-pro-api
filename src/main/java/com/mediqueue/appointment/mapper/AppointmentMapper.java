package com.mediqueue.appointment.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.mediqueue.appointment.dto.AppointmentDto;
import com.mediqueue.appointment.dto.AppointmentHistoryDto;
import com.mediqueue.appointment.dto.UpdateAppointmentRequest;
import com.mediqueue.appointment.entity.Appointment;
import com.mediqueue.appointment.entity.AppointmentHistory;
import com.mediqueue.clinic.entity.Clinic;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.entity.Patient;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AppointmentMapper {

    @Mapping(target = "patient", source = "patient")
    @Mapping(target = "doctor", source = "doctor")
    @Mapping(target = "clinic", source = "clinic")
    @Mapping(target = "endTime", expression = "java(appointment.getEndTime())")
    @Mapping(target = "cancelledByName", expression = "java(appointment.getCancelledBy() != null ? appointment.getCancelledBy().getEmail() : null)")
    @Mapping(target = "isCancellable", expression = "java(appointment.isCancellable())")
    @Mapping(target = "isModifiable", expression = "java(appointment.isModifiable())")
    @Mapping(target = "isPast", expression = "java(appointment.isPast())")
    AppointmentDto toDto(Appointment appointment);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "fullName", expression = "java(patient.getFullName())")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "phone", source = "user.phone")
    AppointmentDto.PatientSummary toPatientSummary(Patient patient);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "fullName", expression = "java(doctor.getFullName())")
    @Mapping(target = "speciality", source = "speciality")
    @Mapping(target = "photoUrl", source = "photoUrl")
    AppointmentDto.DoctorSummary toDoctorSummary(Doctor doctor);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "address", source = "address")
    @Mapping(target = "city", source = "city")
    AppointmentDto.ClinicSummary toClinicSummary(Clinic clinic);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "patient", ignore = true)
    @Mapping(target = "doctor", ignore = true)
    @Mapping(target = "clinic", ignore = true)
    @Mapping(target = "durationMinutes", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "cancelledAt", ignore = true)
    @Mapping(target = "cancelledBy", ignore = true)
    @Mapping(target = "cancellationReason", ignore = true)
    @Mapping(target = "completedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(UpdateAppointmentRequest request, @MappingTarget Appointment appointment);

    @Mapping(target = "appointmentId", source = "appointment.id")
    @Mapping(target = "changedByName", expression = "java(history.getChangedBy() != null ? history.getChangedBy().getEmail() : null)")
    @Mapping(target = "changedByRole", expression = "java(history.getChangedBy() != null ? history.getChangedBy().getRole().name() : null)")
    AppointmentHistoryDto toHistoryDto(AppointmentHistory history);

}
