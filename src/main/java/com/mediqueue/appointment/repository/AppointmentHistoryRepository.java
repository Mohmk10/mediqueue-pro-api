package com.mediqueue.appointment.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mediqueue.appointment.entity.AppointmentHistory;

@Repository
public interface AppointmentHistoryRepository extends JpaRepository<AppointmentHistory, UUID> {

    List<AppointmentHistory> findByAppointmentIdOrderByCreatedAtAsc(UUID appointmentId);

    List<AppointmentHistory> findByAppointmentIdOrderByCreatedAtDesc(UUID appointmentId);

}
