package com.mediqueue.analytics.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.mediqueue.analytics.dto.DailyStatsDto;
import com.mediqueue.analytics.entity.DailyStats;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AnalyticsMapper {

    @Mapping(target = "clinicId", source = "clinic.id")
    @Mapping(target = "doctorId", source = "doctor.id")
    @Mapping(target = "doctorName", expression = "java(stats.getDoctor() != null ? stats.getDoctor().getFullName() : null)")
    @Mapping(target = "occupancyRate", expression = "java(stats.getOccupancyRate())")
    @Mapping(target = "noShowRate", expression = "java(stats.getNoShowRate())")
    @Mapping(target = "completionRate", expression = "java(stats.getCompletionRate())")
    DailyStatsDto toDto(DailyStats stats);

}
