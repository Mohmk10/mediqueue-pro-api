package com.mediqueue.noshow.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.mediqueue.appointment.entity.Appointment;
import com.mediqueue.common.enums.AppointmentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "noshow_predictions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoShowPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id", nullable = false)
    private Appointment appointment;

    @Column(name = "risk_score", precision = 3, scale = 2, nullable = false)
    private BigDecimal riskScore;

    @Column(name = "risk_level", nullable = false, length = 20)
    private String riskLevel;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "factors", columnDefinition = "jsonb")
    @Builder.Default
    private String factors = "{}";

    @Column(name = "model_version", length = 50)
    private String modelVersion;

    @Column(name = "predicted_at")
    @Builder.Default
    private LocalDateTime predictedAt = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "actual_outcome")
    private AppointmentStatus actualOutcome;

    @Column(name = "was_accurate")
    private Boolean wasAccurate;

    public void setActualOutcome(AppointmentStatus status) {
        this.actualOutcome = status;
        boolean wasNoShow = status == AppointmentStatus.NO_SHOW;
        boolean predictedNoShow = riskScore.compareTo(BigDecimal.valueOf(0.5)) >= 0;
        this.wasAccurate = wasNoShow == predictedNoShow;
    }

    public static String calculateRiskLevel(BigDecimal score) {
        if (score.compareTo(BigDecimal.valueOf(0.7)) >= 0) {
            return "HIGH";
        } else if (score.compareTo(BigDecimal.valueOf(0.4)) >= 0) {
            return "MEDIUM";
        } else {
            return "LOW";
        }
    }

}
