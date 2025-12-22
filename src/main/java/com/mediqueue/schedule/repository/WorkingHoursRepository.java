package com.mediqueue.schedule.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mediqueue.common.enums.DayOfWeek;
import com.mediqueue.schedule.entity.WorkingHours;

@Repository
public interface WorkingHoursRepository extends JpaRepository<WorkingHours, UUID> {

    List<WorkingHours> findByDoctorIdOrderByDayOfWeek(UUID doctorId);

    List<WorkingHours> findByDoctorIdAndIsActiveTrue(UUID doctorId);

    Optional<WorkingHours> findByDoctorIdAndDayOfWeek(UUID doctorId, DayOfWeek dayOfWeek);

    @Query("SELECT wh FROM WorkingHours wh WHERE wh.doctor.id = :doctorId AND wh.dayOfWeek = :dayOfWeek AND wh.isActive = true")
    Optional<WorkingHours> findActiveByDoctorIdAndDayOfWeek(@Param("doctorId") UUID doctorId, @Param("dayOfWeek") DayOfWeek dayOfWeek);

    boolean existsByDoctorIdAndDayOfWeek(UUID doctorId, DayOfWeek dayOfWeek);

    void deleteByDoctorId(UUID doctorId);

}
