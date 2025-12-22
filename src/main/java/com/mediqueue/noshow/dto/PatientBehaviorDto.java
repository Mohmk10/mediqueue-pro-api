package com.mediqueue.noshow.dto;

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
public class PatientBehaviorDto {

    private UUID id;
    private UUID patientId;
    private String patientName;

    private Integer totalAppointments;
    private Integer completedAppointments;
    private Integer noShows;
    private Integer lateArrivals;
    private Integer cancellations;
    private Integer lastMinuteCancellations;

    private BigDecimal avgConfirmationDelayHours;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate lastNoShowDate;

    private BigDecimal reliabilityScore;
    private String reliabilityLevel;

    public static String calculateReliabilityLevel(BigDecimal score) {
        if (score == null) return "UNKNOWN";
        if (score.compareTo(BigDecimal.valueOf(0.8)) >= 0) {
            return "EXCELLENT";
        } else if (score.compareTo(BigDecimal.valueOf(0.6)) >= 0) {
            return "GOOD";
        } else if (score.compareTo(BigDecimal.valueOf(0.4)) >= 0) {
            return "MODERATE";
        } else {
            return "POOR";
        }
    }

}
