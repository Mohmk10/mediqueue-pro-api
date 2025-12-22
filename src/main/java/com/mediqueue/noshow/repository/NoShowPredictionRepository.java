package com.mediqueue.noshow.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mediqueue.noshow.entity.NoShowPrediction;

@Repository
public interface NoShowPredictionRepository extends JpaRepository<NoShowPrediction, UUID> {

    Optional<NoShowPrediction> findByAppointmentId(UUID appointmentId);

    @Query("SELECT np FROM NoShowPrediction np WHERE np.appointment.doctor.id = :doctorId AND np.riskScore >= :threshold ORDER BY np.riskScore DESC")
    List<NoShowPrediction> findHighRiskByDoctorId(
            @Param("doctorId") UUID doctorId,
            @Param("threshold") BigDecimal threshold
    );

    @Query("SELECT np FROM NoShowPrediction np WHERE np.appointment.scheduledAt BETWEEN :start AND :end AND np.riskScore >= :threshold")
    List<NoShowPrediction> findHighRiskInDateRange(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("threshold") BigDecimal threshold
    );

    @Query("SELECT COUNT(np) FROM NoShowPrediction np WHERE np.wasAccurate = true")
    long countAccuratePredictions();

    @Query("SELECT COUNT(np) FROM NoShowPrediction np WHERE np.actualOutcome IS NOT NULL")
    long countEvaluatedPredictions();

    @Query("SELECT AVG(CASE WHEN np.wasAccurate = true THEN 1.0 ELSE 0.0 END) FROM NoShowPrediction np WHERE np.actualOutcome IS NOT NULL")
    BigDecimal getAccuracyRate();

    @Query("SELECT np FROM NoShowPrediction np WHERE np.actualOutcome IS NULL AND np.appointment.scheduledAt < :now")
    List<NoShowPrediction> findPendingEvaluation(@Param("now") LocalDateTime now);

}
