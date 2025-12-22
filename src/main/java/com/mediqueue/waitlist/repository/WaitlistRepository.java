package com.mediqueue.waitlist.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mediqueue.common.enums.WaitlistStatus;
import com.mediqueue.waitlist.entity.WaitlistEntry;

@Repository
public interface WaitlistRepository extends JpaRepository<WaitlistEntry, UUID> {

    List<WaitlistEntry> findByPatientIdAndStatusIn(UUID patientId, List<WaitlistStatus> statuses);

    List<WaitlistEntry> findByDoctorIdAndStatusOrderByUrgencyLevelDescCreatedAtAsc(UUID doctorId, WaitlistStatus status);

    @Query("SELECT w FROM WaitlistEntry w WHERE w.doctor.id = :doctorId AND w.status = 'WAITING' ORDER BY w.urgencyLevel DESC, w.createdAt ASC")
    List<WaitlistEntry> findWaitingByDoctorId(@Param("doctorId") UUID doctorId);

    @Query("SELECT w FROM WaitlistEntry w WHERE w.status = 'NOTIFIED' AND w.responseDeadline < :now")
    List<WaitlistEntry> findExpiredNotifications(@Param("now") LocalDateTime now);

    boolean existsByPatientIdAndDoctorIdAndStatusIn(UUID patientId, UUID doctorId, List<WaitlistStatus> statuses);

    Optional<WaitlistEntry> findByPatientIdAndDoctorIdAndStatus(UUID patientId, UUID doctorId, WaitlistStatus status);

    @Query("SELECT COUNT(w) FROM WaitlistEntry w WHERE w.doctor.id = :doctorId AND w.status = 'WAITING'")
    long countWaitingByDoctorId(@Param("doctorId") UUID doctorId);

    @Query("SELECT w FROM WaitlistEntry w WHERE w.patient.id = :patientId ORDER BY w.createdAt DESC")
    List<WaitlistEntry> findByPatientId(@Param("patientId") UUID patientId);

}
