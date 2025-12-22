package com.mediqueue.analytics.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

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
public class DailyStatsDto {

    private UUID id;
    private UUID clinicId;
    private UUID doctorId;
    private String doctorName;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    private Integer totalSlots;
    private Integer bookedSlots;
    private Integer completedAppointments;
    private Integer noShows;
    private Integer cancellations;

    private BigDecimal avgWaitTimeMinutes;
    private BigDecimal avgConsultationTimeMinutes;

    private Integer newPatients;
    private Integer returningPatients;

    private BigDecimal occupancyRate;
    private BigDecimal noShowRate;
    private BigDecimal completionRate;

}
