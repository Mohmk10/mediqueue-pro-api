package com.mediqueue.appointment.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mediqueue.appointment.entity.Appointment;
import com.mediqueue.common.enums.AppointmentStatus;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    Page<Appointment> findByPatientIdOrderByScheduledAtDesc(UUID patientId, Pageable pageable);

    Page<Appointment> findByDoctorIdOrderByScheduledAtDesc(UUID doctorId, Pageable pageable);

    @Query(value = "SELECT * FROM appointments a WHERE a.doctor_id = :doctorId AND DATE(a.scheduled_at) = DATE(:date) ORDER BY a.scheduled_at", nativeQuery = true)
    List<Appointment> findByDoctorIdAndDate(@Param("doctorId") UUID doctorId, @Param("date") LocalDateTime date);

    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId AND a.scheduledAt BETWEEN :start AND :end ORDER BY a.scheduledAt")
    List<Appointment> findByDoctorIdAndDateRange(
            @Param("doctorId") UUID doctorId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("SELECT a FROM Appointment a WHERE a.patient.id = :patientId AND a.scheduledAt >= :now AND a.status NOT IN ('CANCELLED', 'NO_SHOW', 'COMPLETED') ORDER BY a.scheduledAt")
    List<Appointment> findUpcomingByPatientId(@Param("patientId") UUID patientId, @Param("now") LocalDateTime now);

    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId AND a.scheduledAt >= :now AND a.status NOT IN ('CANCELLED', 'NO_SHOW', 'COMPLETED') ORDER BY a.scheduledAt")
    List<Appointment> findUpcomingByDoctorId(@Param("doctorId") UUID doctorId, @Param("now") LocalDateTime now);

    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId AND a.scheduledAt = :scheduledAt AND a.status NOT IN ('CANCELLED', 'NO_SHOW')")
    List<Appointment> findConflictingAppointments(
            @Param("doctorId") UUID doctorId,
            @Param("scheduledAt") LocalDateTime scheduledAt
    );

    @Query(value = "SELECT * FROM appointments a WHERE a.doctor_id = :doctorId AND " +
            "((a.scheduled_at <= :start AND a.scheduled_at + (a.duration_minutes * INTERVAL '1 minute') > :start) OR " +
            "(a.scheduled_at >= :start AND a.scheduled_at < :end)) AND " +
            "a.status NOT IN ('CANCELLED', 'NO_SHOW')", nativeQuery = true)
    List<Appointment> findOverlappingAppointments(
            @Param("doctorId") UUID doctorId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("SELECT a FROM Appointment a WHERE a.status = :status AND a.scheduledAt BETWEEN :start AND :end")
    List<Appointment> findByStatusAndDateRange(
            @Param("status") AppointmentStatus status,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.patient.id = :patientId AND a.status = 'NO_SHOW'")
    int countNoShowsByPatientId(@Param("patientId") UUID patientId);

    @Query(value = "SELECT COUNT(*) FROM appointments a WHERE a.doctor_id = :doctorId AND DATE(a.scheduled_at) = DATE(:date) AND a.status NOT IN ('CANCELLED', 'NO_SHOW')", nativeQuery = true)
    int countAppointmentsByDoctorAndDate(@Param("doctorId") UUID doctorId, @Param("date") LocalDateTime date);

    Page<Appointment> findByStatus(AppointmentStatus status, Pageable pageable);

    @Query("SELECT a FROM Appointment a WHERE a.patient.id = :patientId AND a.status IN :statuses ORDER BY a.scheduledAt DESC")
    Page<Appointment> findByPatientIdAndStatusIn(
            @Param("patientId") UUID patientId,
            @Param("statuses") List<AppointmentStatus> statuses,
            Pageable pageable
    );

    @Query(value = "SELECT COUNT(*) FROM appointments a WHERE a.doctor_id = :doctorId AND DATE(a.scheduled_at) = :date", nativeQuery = true)
    long countByDoctorIdAndDate(@Param("doctorId") UUID doctorId, @Param("date") java.time.LocalDate date);

    @Query(value = "SELECT COUNT(*) FROM appointments a WHERE a.doctor_id = :doctorId AND DATE(a.scheduled_at) = :date AND a.status = :status", nativeQuery = true)
    long countByDoctorIdAndDateAndStatus(
            @Param("doctorId") UUID doctorId,
            @Param("date") java.time.LocalDate date,
            @Param("status") String status
    );

}
