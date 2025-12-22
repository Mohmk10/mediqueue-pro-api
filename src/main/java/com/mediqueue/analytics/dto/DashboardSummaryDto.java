package com.mediqueue.analytics.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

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
public class DashboardSummaryDto {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    private Integer todayAppointments;
    private Integer completedToday;
    private Integer pendingToday;
    private Integer noShowsToday;

    private Integer patientsInQueue;
    private BigDecimal avgWaitTimeMinutes;

    private Integer weeklyAppointments;
    private Integer weeklyCompleted;
    private Integer weeklyNoShows;

    private BigDecimal weeklyOccupancyRate;
    private BigDecimal weeklyNoShowRate;
    private BigDecimal weeklyCompletionRate;

    private Integer monthlyNewPatients;
    private Integer monthlyReturningPatients;

    private Integer pendingPreconsultations;
    private Integer highRiskAppointments;
    private Integer waitlistCount;

}
