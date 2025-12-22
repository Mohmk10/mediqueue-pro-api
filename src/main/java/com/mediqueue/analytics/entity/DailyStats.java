package com.mediqueue.analytics.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.mediqueue.clinic.entity.Clinic;
import com.mediqueue.user.entity.Doctor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "daily_stats", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"clinic_id", "doctor_id", "date"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyStats {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clinic_id")
    private Clinic clinic;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "total_slots")
    @Builder.Default
    private Integer totalSlots = 0;

    @Column(name = "booked_slots")
    @Builder.Default
    private Integer bookedSlots = 0;

    @Column(name = "completed_appointments")
    @Builder.Default
    private Integer completedAppointments = 0;

    @Column(name = "no_shows")
    @Builder.Default
    private Integer noShows = 0;

    @Column(name = "cancellations")
    @Builder.Default
    private Integer cancellations = 0;

    @Column(name = "avg_wait_time_minutes", precision = 5, scale = 2)
    private BigDecimal avgWaitTimeMinutes;

    @Column(name = "avg_consultation_time_minutes", precision = 5, scale = 2)
    private BigDecimal avgConsultationTimeMinutes;

    @Column(name = "new_patients")
    @Builder.Default
    private Integer newPatients = 0;

    @Column(name = "returning_patients")
    @Builder.Default
    private Integer returningPatients = 0;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public BigDecimal getOccupancyRate() {
        if (totalSlots == null || totalSlots == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf((double) bookedSlots / totalSlots * 100)
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }

    public BigDecimal getNoShowRate() {
        if (bookedSlots == null || bookedSlots == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf((double) noShows / bookedSlots * 100)
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }

    public BigDecimal getCompletionRate() {
        if (bookedSlots == null || bookedSlots == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf((double) completedAppointments / bookedSlots * 100)
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }

}
