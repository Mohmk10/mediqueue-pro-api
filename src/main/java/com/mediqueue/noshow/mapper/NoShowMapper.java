package com.mediqueue.noshow.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.mediqueue.noshow.dto.NoShowPredictionDto;
import com.mediqueue.noshow.dto.PatientBehaviorDto;
import com.mediqueue.noshow.entity.NoShowPrediction;
import com.mediqueue.noshow.entity.PatientBehavior;

import java.math.BigDecimal;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface NoShowMapper {

    @Mapping(target = "appointmentId", source = "appointment.id")
    @Mapping(target = "patientId", source = "appointment.patient.id")
    @Mapping(target = "patientName", expression = "java(prediction.getAppointment().getPatient().getFullName())")
    @Mapping(target = "appointmentTime", source = "appointment.scheduledAt")
    NoShowPredictionDto toDto(NoShowPrediction prediction);

    @Mapping(target = "patientId", source = "patient.id")
    @Mapping(target = "patientName", expression = "java(behavior.getPatient().getFullName())")
    @Mapping(target = "reliabilityLevel", source = "reliabilityScore", qualifiedByName = "toReliabilityLevel")
    PatientBehaviorDto toDto(PatientBehavior behavior);

    @Named("toReliabilityLevel")
    default String toReliabilityLevel(BigDecimal score) {
        return PatientBehaviorDto.calculateReliabilityLevel(score);
    }

}
