package com.mediqueue.noshow.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.mediqueue.user.entity.Patient;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "patient_behavior")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientBehavior {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false, unique = true)
    private Patient patient;

    @Column(name = "total_appointments")
    @Builder.Default
    private Integer totalAppointments = 0;

    @Column(name = "completed_appointments")
    @Builder.Default
    private Integer completedAppointments = 0;

    @Column(name = "no_shows")
    @Builder.Default
    private Integer noShows = 0;

    @Column(name = "late_arrivals")
    @Builder.Default
    private Integer lateArrivals = 0;

    @Column(name = "cancellations")
    @Builder.Default
    private Integer cancellations = 0;

    @Column(name = "last_minute_cancellations")
    @Builder.Default
    private Integer lastMinuteCancellations = 0;

    @Column(name = "avg_confirmation_delay_hours", precision = 5, scale = 2)
    private BigDecimal avgConfirmationDelayHours;

    @Column(name = "last_no_show_date")
    private LocalDate lastNoShowDate;

    @Column(name = "reliability_score", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal reliabilityScore = BigDecimal.ONE;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        calculateReliabilityScore();
    }

    public void incrementTotalAppointments() {
        this.totalAppointments++;
    }

    public void incrementCompletedAppointments() {
        this.completedAppointments++;
    }

    public void incrementNoShows() {
        this.noShows++;
        this.lastNoShowDate = LocalDate.now();
    }

    public void incrementCancellations(boolean isLastMinute) {
        this.cancellations++;
        if (isLastMinute) {
            this.lastMinuteCancellations++;
        }
    }

    public void incrementLateArrivals() {
        this.lateArrivals++;
    }

    private void calculateReliabilityScore() {
        if (totalAppointments == 0) {
            reliabilityScore = BigDecimal.ONE;
            return;
        }

        double completed = completedAppointments;
        double total = totalAppointments;
        double noShowPenalty = noShows * 0.15;
        double cancellationPenalty = lastMinuteCancellations * 0.05;

        double score = (completed / total) - noShowPenalty - cancellationPenalty;
        score = Math.max(0, Math.min(1, score));

        reliabilityScore = BigDecimal.valueOf(score).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    public static PatientBehavior createForPatient(Patient patient) {
        return PatientBehavior.builder()
                .patient(patient)
                .totalAppointments(0)
                .completedAppointments(0)
                .noShows(0)
                .lateArrivals(0)
                .cancellations(0)
                .lastMinuteCancellations(0)
                .reliabilityScore(BigDecimal.ONE)
                .build();
    }

}
