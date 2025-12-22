package com.mediqueue.schedule.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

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
public class TimeSlotDto {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime startTime;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime endTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime startDateTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime endDateTime;

    private Integer durationMinutes;
    private Boolean isAvailable;

    public static TimeSlotDto of(LocalDate date, LocalTime startTime, LocalTime endTime, int durationMinutes, boolean available) {
        return TimeSlotDto.builder()
                .date(date)
                .startTime(startTime)
                .endTime(endTime)
                .startDateTime(LocalDateTime.of(date, startTime))
                .endDateTime(LocalDateTime.of(date, endTime))
                .durationMinutes(durationMinutes)
                .isAvailable(available)
                .build();
    }

}
