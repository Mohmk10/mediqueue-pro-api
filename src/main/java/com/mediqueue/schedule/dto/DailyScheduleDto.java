package com.mediqueue.schedule.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.mediqueue.common.enums.DayOfWeek;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DailyScheduleDto {

    private UUID doctorId;
    private String doctorName;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    private DayOfWeek dayOfWeek;
    private Boolean isWorkingDay;
    private Boolean isHoliday;
    private String holidayReason;
    private WorkingHoursDto workingHours;
    private List<TimeSlotDto> availableSlots;
    private Integer totalSlots;
    private Integer availableSlotsCount;

}
