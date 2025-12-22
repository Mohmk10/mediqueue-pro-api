package com.mediqueue.schedule.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mediqueue.schedule.entity.Holiday;

@Repository
public interface HolidayRepository extends JpaRepository<Holiday, UUID> {

    List<Holiday> findByDoctorIdOrderByDateAsc(UUID doctorId);

    Optional<Holiday> findByDoctorIdAndDate(UUID doctorId, LocalDate date);

    @Query("SELECT h FROM Holiday h WHERE h.doctor.id = :doctorId AND h.date BETWEEN :startDate AND :endDate ORDER BY h.date")
    List<Holiday> findByDoctorIdAndDateBetween(
            @Param("doctorId") UUID doctorId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("SELECT h FROM Holiday h WHERE h.doctor.id = :doctorId AND h.date >= :date ORDER BY h.date")
    List<Holiday> findUpcomingByDoctorId(@Param("doctorId") UUID doctorId, @Param("date") LocalDate date);

    boolean existsByDoctorIdAndDate(UUID doctorId, LocalDate date);

    void deleteByDoctorId(UUID doctorId);

}
