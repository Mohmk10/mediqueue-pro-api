package com.mediqueue.queue.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mediqueue.common.enums.QueueStatus;
import com.mediqueue.queue.entity.QueueEntry;

@Repository
public interface QueueEntryRepository extends JpaRepository<QueueEntry, UUID> {

    @Query("SELECT q FROM QueueEntry q WHERE q.doctor.id = :doctorId AND q.status IN ('WAITING', 'CALLED') ORDER BY q.position")
    List<QueueEntry> findActiveByDoctorId(@Param("doctorId") UUID doctorId);

    @Query(value = "SELECT * FROM queue_entries q WHERE q.doctor_id = :doctorId AND DATE(q.checked_in_at) = DATE(:date) ORDER BY q.position", nativeQuery = true)
    List<QueueEntry> findByDoctorIdAndDate(@Param("doctorId") UUID doctorId, @Param("date") LocalDateTime date);

    Optional<QueueEntry> findByAppointmentId(UUID appointmentId);

    @Query(value = "SELECT * FROM queue_entries q WHERE q.doctor_id = :doctorId AND q.status = 'WAITING' ORDER BY q.position LIMIT 1", nativeQuery = true)
    Optional<QueueEntry> findNextWaiting(@Param("doctorId") UUID doctorId);

    @Query(value = "SELECT * FROM queue_entries q WHERE q.doctor_id = :doctorId AND q.status = 'CALLED' ORDER BY q.called_at DESC LIMIT 1", nativeQuery = true)
    Optional<QueueEntry> findCurrentCalled(@Param("doctorId") UUID doctorId);

    @Query("SELECT q FROM QueueEntry q WHERE q.doctor.id = :doctorId AND q.status = 'IN_CONSULTATION'")
    Optional<QueueEntry> findInConsultation(@Param("doctorId") UUID doctorId);

    @Query(value = "SELECT MAX(q.position) FROM queue_entries q WHERE q.doctor_id = :doctorId AND DATE(q.checked_in_at) = CURRENT_DATE", nativeQuery = true)
    Optional<Integer> findMaxPositionByDoctorIdToday(@Param("doctorId") UUID doctorId);

    @Query("SELECT COUNT(q) FROM QueueEntry q WHERE q.doctor.id = :doctorId AND q.status = 'WAITING'")
    int countWaitingByDoctorId(@Param("doctorId") UUID doctorId);

    @Query("SELECT COUNT(q) FROM QueueEntry q WHERE q.doctor.id = :doctorId AND q.status = 'WAITING' AND q.position < :position")
    int countWaitingAhead(@Param("doctorId") UUID doctorId, @Param("position") int position);

    @Modifying
    @Query("UPDATE QueueEntry q SET q.position = q.position - 1 WHERE q.doctor.id = :doctorId AND q.position > :position AND q.status = 'WAITING'")
    void decrementPositionsAfter(@Param("doctorId") UUID doctorId, @Param("position") int position);

    boolean existsByAppointmentId(UUID appointmentId);

    @Query("SELECT q FROM QueueEntry q WHERE q.appointment.patient.id = :patientId AND q.status IN ('WAITING', 'CALLED') ORDER BY q.checkedInAt DESC")
    List<QueueEntry> findActiveByPatientId(@Param("patientId") UUID patientId);

    @Query("SELECT AVG(q.estimatedWaitMinutes) FROM QueueEntry q WHERE q.doctor.id = :doctorId AND q.status = 'WAITING'")
    Double getAverageWaitTimeByDoctorId(@Param("doctorId") UUID doctorId);

}
