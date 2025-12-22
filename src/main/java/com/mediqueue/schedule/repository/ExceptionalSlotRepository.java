package com.mediqueue.schedule.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mediqueue.schedule.entity.ExceptionalSlot;

@Repository
public interface ExceptionalSlotRepository extends JpaRepository<ExceptionalSlot, UUID> {

    List<ExceptionalSlot> findByDoctorIdOrderByDateAscStartTimeAsc(UUID doctorId);

    List<ExceptionalSlot> findByDoctorIdAndDate(UUID doctorId, LocalDate date);

    @Query("SELECT es FROM ExceptionalSlot es WHERE es.doctor.id = :doctorId AND es.date BETWEEN :startDate AND :endDate ORDER BY es.date, es.startTime")
    List<ExceptionalSlot> findByDoctorIdAndDateBetween(
            @Param("doctorId") UUID doctorId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("SELECT es FROM ExceptionalSlot es WHERE es.doctor.id = :doctorId AND es.date = :date AND es.isAvailable = true ORDER BY es.startTime")
    List<ExceptionalSlot> findAvailableByDoctorIdAndDate(@Param("doctorId") UUID doctorId, @Param("date") LocalDate date);

    @Query("SELECT es FROM ExceptionalSlot es WHERE es.doctor.id = :doctorId AND es.date = :date AND es.isAvailable = false ORDER BY es.startTime")
    List<ExceptionalSlot> findBlockedByDoctorIdAndDate(@Param("doctorId") UUID doctorId, @Param("date") LocalDate date);

    void deleteByDoctorId(UUID doctorId);

}
