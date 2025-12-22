package com.mediqueue.analytics.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mediqueue.analytics.entity.DailyStats;

@Repository
public interface DailyStatsRepository extends JpaRepository<DailyStats, UUID> {

    Optional<DailyStats> findByDoctorIdAndDate(UUID doctorId, LocalDate date);

    Optional<DailyStats> findByClinicIdAndDoctorIdAndDate(UUID clinicId, UUID doctorId, LocalDate date);

    List<DailyStats> findByDoctorIdAndDateBetweenOrderByDateAsc(UUID doctorId, LocalDate startDate, LocalDate endDate);

    List<DailyStats> findByClinicIdAndDateBetweenOrderByDateAsc(UUID clinicId, LocalDate startDate, LocalDate endDate);

    @Query("SELECT SUM(ds.completedAppointments) FROM DailyStats ds WHERE ds.doctor.id = :doctorId AND ds.date BETWEEN :startDate AND :endDate")
    Long sumCompletedByDoctorAndDateRange(
            @Param("doctorId") UUID doctorId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("SELECT SUM(ds.noShows) FROM DailyStats ds WHERE ds.doctor.id = :doctorId AND ds.date BETWEEN :startDate AND :endDate")
    Long sumNoShowsByDoctorAndDateRange(
            @Param("doctorId") UUID doctorId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("SELECT AVG(ds.avgWaitTimeMinutes) FROM DailyStats ds WHERE ds.doctor.id = :doctorId AND ds.date BETWEEN :startDate AND :endDate")
    Double avgWaitTimeByDoctorAndDateRange(
            @Param("doctorId") UUID doctorId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("SELECT SUM(ds.bookedSlots), SUM(ds.totalSlots) FROM DailyStats ds WHERE ds.clinic.id = :clinicId AND ds.date BETWEEN :startDate AND :endDate")
    Object[] getClinicOccupancyStats(
            @Param("clinicId") UUID clinicId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

}
