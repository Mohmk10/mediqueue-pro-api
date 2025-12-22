package com.mediqueue.waitlist.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mediqueue.appointment.entity.Appointment;
import com.mediqueue.appointment.repository.AppointmentRepository;
import com.mediqueue.common.enums.AppointmentStatus;
import com.mediqueue.common.enums.WaitlistStatus;
import com.mediqueue.common.exception.BusinessException;
import com.mediqueue.common.exception.ErrorCode;
import com.mediqueue.common.exception.ResourceNotFoundException;
import com.mediqueue.security.entity.User;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.entity.Patient;
import com.mediqueue.user.repository.DoctorRepository;
import com.mediqueue.user.repository.PatientRepository;
import com.mediqueue.waitlist.dto.CreateWaitlistRequest;
import com.mediqueue.waitlist.dto.WaitlistEntryDto;
import com.mediqueue.waitlist.entity.WaitlistEntry;
import com.mediqueue.waitlist.mapper.WaitlistMapper;
import com.mediqueue.waitlist.repository.WaitlistRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class WaitlistService {

    private static final int RESPONSE_DEADLINE_MINUTES = 30;

    private final WaitlistRepository waitlistRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final WaitlistMapper mapper;

    @Transactional
    public WaitlistEntryDto addToWaitlist(CreateWaitlistRequest request) {
        User currentUser = getCurrentUser();
        Patient patient = patientRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PATIENT_NOT_FOUND));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.DOCTOR_NOT_FOUND));

        if (waitlistRepository.existsByPatientIdAndDoctorIdAndStatusIn(
                patient.getId(), doctor.getId(), 
                List.of(WaitlistStatus.WAITING, WaitlistStatus.NOTIFIED))) {
            throw new BusinessException(ErrorCode.ALREADY_ON_WAITLIST);
        }

        WaitlistEntry entry = mapper.toEntity(request);
        entry.setPatient(patient);
        entry.setDoctor(doctor);
        entry.setStatus(WaitlistStatus.WAITING);

        entry = waitlistRepository.save(entry);
        log.info("Patient {} added to waitlist for doctor {}", patient.getId(), doctor.getId());

        return mapper.toDto(entry);
    }

    @Transactional(readOnly = true)
    public List<WaitlistEntryDto> getMyWaitlistEntries() {
        User currentUser = getCurrentUser();
        Patient patient = patientRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PATIENT_NOT_FOUND));

        return waitlistRepository.findByPatientId(patient.getId()).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WaitlistEntryDto> getDoctorWaitlist(UUID doctorId) {
        return waitlistRepository.findWaitingByDoctorId(doctorId).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Transactional
    public WaitlistEntryDto notifyPatient(UUID entryId, UUID appointmentId) {
        WaitlistEntry entry = waitlistRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.WAITLIST_ENTRY_NOT_FOUND));

        if (entry.getStatus() != WaitlistStatus.WAITING) {
            throw new BusinessException(ErrorCode.WAITLIST_ENTRY_NOT_FOUND, 
                    "Cette entrée n'est plus en attente");
        }

        LocalDateTime deadline = LocalDateTime.now().plusMinutes(RESPONSE_DEADLINE_MINUTES);
        entry.notify(deadline);

        entry = waitlistRepository.save(entry);
        log.info("Patient {} notified for waitlist entry {}, deadline: {}", 
                entry.getPatient().getId(), entryId, deadline);

        return mapper.toDto(entry);
    }

    @Transactional
    public WaitlistEntryDto acceptSlot(UUID entryId, UUID appointmentId) {
        WaitlistEntry entry = waitlistRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.WAITLIST_ENTRY_NOT_FOUND));

        if (entry.getStatus() != WaitlistStatus.NOTIFIED) {
            throw new BusinessException(ErrorCode.WAITLIST_ENTRY_NOT_FOUND, 
                    "Aucune notification en attente de réponse");
        }

        if (entry.getResponseDeadline() != null && 
            LocalDateTime.now().isAfter(entry.getResponseDeadline())) {
            entry.expire();
            waitlistRepository.save(entry);
            throw new BusinessException(ErrorCode.WAITLIST_ENTRY_NOT_FOUND, 
                    "Le délai de réponse est expiré");
        }

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.APPOINTMENT_NOT_FOUND));

        entry.assign(appointment);
        entry = waitlistRepository.save(entry);

        log.info("Waitlist entry {} assigned to appointment {}", entryId, appointmentId);
        return mapper.toDto(entry);
    }

    @Transactional
    public void cancelWaitlistEntry(UUID entryId) {
        WaitlistEntry entry = waitlistRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.WAITLIST_ENTRY_NOT_FOUND));

        if (!entry.isActive()) {
            throw new BusinessException(ErrorCode.WAITLIST_ENTRY_NOT_FOUND, 
                    "Cette entrée ne peut plus être annulée");
        }

        entry.cancel();
        waitlistRepository.save(entry);
        log.info("Waitlist entry {} cancelled", entryId);
    }

    @Transactional
    public void notifyNextInLine(UUID doctorId) {
        List<WaitlistEntry> waiting = waitlistRepository.findWaitingByDoctorId(doctorId);

        if (!waiting.isEmpty()) {
            WaitlistEntry next = waiting.get(0);
            LocalDateTime deadline = LocalDateTime.now().plusMinutes(RESPONSE_DEADLINE_MINUTES);
            next.notify(deadline);
            waitlistRepository.save(next);

            log.info("Next patient {} notified for doctor {}", next.getPatient().getId(), doctorId);
        }
    }

    @Scheduled(fixedRate = 300000)
    @Transactional
    public void processExpiredNotifications() {
        List<WaitlistEntry> expired = waitlistRepository.findExpiredNotifications(LocalDateTime.now());

        for (WaitlistEntry entry : expired) {
            entry.expire();
            waitlistRepository.save(entry);

            notifyNextInLine(entry.getDoctor().getId());
        }

        if (!expired.isEmpty()) {
            log.info("Processed {} expired waitlist notifications", expired.size());
        }
    }

    @Transactional
    public void onAppointmentCancelled(Appointment appointment) {
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            notifyNextInLine(appointment.getDoctor().getId());
        }
    }

    @Transactional(readOnly = true)
    public long countWaiting(UUID doctorId) {
        return waitlistRepository.countWaitingByDoctorId(doctorId);
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

}
