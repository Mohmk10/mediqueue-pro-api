package com.mediqueue.reminder.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mediqueue.common.enums.ReminderStatus;
import com.mediqueue.common.enums.ReminderType;
import com.mediqueue.reminder.entity.Reminder;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, UUID> {

    List<Reminder> findByAppointmentId(UUID appointmentId);

    List<Reminder> findByAppointmentIdAndType(UUID appointmentId, ReminderType type);

    @Query("SELECT r FROM Reminder r WHERE r.status = :status AND r.scheduledAt <= :now ORDER BY r.scheduledAt")
    List<Reminder> findPendingReminders(
            @Param("status") ReminderStatus status,
            @Param("now") LocalDateTime now
    );

    @Query("SELECT r FROM Reminder r WHERE r.status = 'PENDING' AND r.scheduledAt <= :now ORDER BY r.scheduledAt")
    List<Reminder> findDueReminders(@Param("now") LocalDateTime now);

    @Query("SELECT r FROM Reminder r WHERE r.status = 'FAILED' AND r.scheduledAt >= :since")
    List<Reminder> findFailedSince(@Param("since") LocalDateTime since);

    @Query("SELECT COUNT(r) FROM Reminder r WHERE r.appointment.id = :appointmentId AND r.type = :type AND r.status != 'FAILED'")
    long countByAppointmentAndType(@Param("appointmentId") UUID appointmentId, @Param("type") ReminderType type);

    boolean existsByAppointmentIdAndTypeAndStatusNot(UUID appointmentId, ReminderType type, ReminderStatus status);

    @Modifying
    @Query("UPDATE Reminder r SET r.status = 'FAILED', r.errorMessage = 'Appointment cancelled' WHERE r.appointment.id = :appointmentId AND r.status = 'PENDING'")
    void cancelPendingByAppointmentId(@Param("appointmentId") UUID appointmentId);

    @Query("SELECT r FROM Reminder r WHERE r.appointment.doctor.id = :doctorId AND r.scheduledAt BETWEEN :start AND :end")
    List<Reminder> findByDoctorAndDateRange(
            @Param("doctorId") UUID doctorId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

}
