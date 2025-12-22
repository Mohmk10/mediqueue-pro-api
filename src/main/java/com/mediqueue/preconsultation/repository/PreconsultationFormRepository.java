package com.mediqueue.preconsultation.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mediqueue.preconsultation.entity.PreconsultationForm;

@Repository
public interface PreconsultationFormRepository extends JpaRepository<PreconsultationForm, UUID> {

    Optional<PreconsultationForm> findByAppointmentId(UUID appointmentId);

    boolean existsByAppointmentId(UUID appointmentId);

    @Query("SELECT pf FROM PreconsultationForm pf WHERE pf.appointment.doctor.id = :doctorId AND pf.submittedAt IS NOT NULL AND pf.reviewedAt IS NULL")
    List<PreconsultationForm> findPendingReviewByDoctorId(@Param("doctorId") UUID doctorId);

    @Query("SELECT pf FROM PreconsultationForm pf WHERE pf.appointment.patient.id = :patientId ORDER BY pf.createdAt DESC")
    List<PreconsultationForm> findByPatientId(@Param("patientId") UUID patientId);

    @Query("SELECT COUNT(pf) FROM PreconsultationForm pf WHERE pf.appointment.doctor.id = :doctorId AND pf.submittedAt IS NOT NULL AND pf.reviewedAt IS NULL")
    long countPendingReviewByDoctorId(@Param("doctorId") UUID doctorId);

}
