package com.mediqueue.schedule.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.mediqueue.schedule.dto.CreateExceptionalSlotRequest;
import com.mediqueue.schedule.dto.CreateHolidayRequest;
import com.mediqueue.schedule.dto.CreateWorkingHoursRequest;
import com.mediqueue.schedule.dto.ExceptionalSlotDto;
import com.mediqueue.schedule.dto.HolidayDto;
import com.mediqueue.schedule.dto.WorkingHoursDto;
import com.mediqueue.schedule.entity.ExceptionalSlot;
import com.mediqueue.schedule.entity.Holiday;
import com.mediqueue.schedule.entity.WorkingHours;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ScheduleMapper {

    @Mapping(target = "doctorId", source = "doctor.id")
    WorkingHoursDto toDto(WorkingHours workingHours);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "doctor", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    WorkingHours toEntity(CreateWorkingHoursRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "doctor", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    void updateEntity(CreateWorkingHoursRequest request, @MappingTarget WorkingHours workingHours);

    @Mapping(target = "doctorId", source = "doctor.id")
    HolidayDto toDto(Holiday holiday);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "doctor", ignore = true)
    Holiday toEntity(CreateHolidayRequest request);

    @Mapping(target = "doctorId", source = "doctor.id")
    ExceptionalSlotDto toDto(ExceptionalSlot exceptionalSlot);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "doctor", ignore = true)
    ExceptionalSlot toEntity(CreateExceptionalSlotRequest request);

}
