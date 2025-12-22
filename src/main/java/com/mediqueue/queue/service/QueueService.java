package com.mediqueue.queue.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mediqueue.appointment.entity.Appointment;
import com.mediqueue.appointment.repository.AppointmentRepository;
import com.mediqueue.common.enums.AppointmentStatus;
import com.mediqueue.common.enums.QueueStatus;
import com.mediqueue.common.exception.BusinessException;
import com.mediqueue.common.exception.ErrorCode;
import com.mediqueue.common.exception.ResourceNotFoundException;
import com.mediqueue.queue.dto.QueueEntryDto;
import com.mediqueue.queue.dto.QueueEventDto;
import com.mediqueue.queue.dto.QueueStateDto;
import com.mediqueue.queue.entity.QueueEntry;
import com.mediqueue.queue.mapper.QueueMapper;
import com.mediqueue.queue.repository.QueueEntryRepository;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.repository.DoctorRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class QueueService {

    private final QueueEntryRepository queueEntryRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final QueueMapper queueMapper;
    private final QueueWebSocketService webSocketService;

    private static final int DEFAULT_CONSULTATION_DURATION = 30;

    @Transactional
    public QueueEntryDto checkIn(UUID appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.APPOINTMENT_NOT_FOUND));

        if (queueEntryRepository.existsByAppointmentId(appointmentId)) {
            throw new BusinessException(ErrorCode.PATIENT_ALREADY_IN_QUEUE);
        }

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED && 
            appointment.getStatus() != AppointmentStatus.SCHEDULED) {
            throw new BusinessException(ErrorCode.QUEUE_OPERATION_NOT_ALLOWED, 
                    "Le rendez-vous doit être confirmé ou planifié pour rejoindre la file");
        }

        Doctor doctor = appointment.getDoctor();
        int nextPosition = queueEntryRepository.findMaxPositionByDoctorIdToday(doctor.getId())
                .orElse(0) + 1;

        int waitingCount = queueEntryRepository.countWaitingByDoctorId(doctor.getId());
        int estimatedWait = waitingCount * doctor.getConsultationDurationMinutes();

        QueueEntry entry = QueueEntry.builder()
                .appointment(appointment)
                .doctor(doctor)
                .position(nextPosition)
                .status(QueueStatus.WAITING)
                .checkedInAt(LocalDateTime.now())
                .estimatedWaitMinutes(estimatedWait)
                .build();

        entry = queueEntryRepository.save(entry);

        appointment.setStatus(AppointmentStatus.CHECKED_IN);
        appointmentRepository.save(appointment);

        QueueEntryDto dto = toDto(entry);
        QueueStateDto state = getQueueState(doctor.getId());

        webSocketService.broadcastToDoctor(doctor.getId(), QueueEventDto.patientCheckedIn(dto, state));
        webSocketService.sendToPatient(appointment.getPatient().getId(), QueueEventDto.patientCheckedIn(dto, state));

        log.info("Patient checked in: appointment={}, position={}", appointmentId, nextPosition);

        return dto;
    }

    @Transactional
    public QueueEntryDto callNextPatient(UUID doctorId) {
        QueueEntry currentCalled = queueEntryRepository.findCurrentCalled(doctorId).orElse(null);
        if (currentCalled != null) {
            currentCalled.setStatus(QueueStatus.SKIPPED);
            queueEntryRepository.save(currentCalled);
        }

        QueueEntry next = queueEntryRepository.findNextWaiting(doctorId)
                .orElseThrow(() -> new BusinessException(ErrorCode.QUEUE_ENTRY_NOT_FOUND, 
                        "Aucun patient en attente"));

        next.setStatus(QueueStatus.CALLED);
        next.setCalledAt(LocalDateTime.now());
        next = queueEntryRepository.save(next);

        Appointment appointment = next.getAppointment();
        appointment.setStatus(AppointmentStatus.IN_QUEUE);
        appointmentRepository.save(appointment);

        QueueEntryDto dto = toDto(next);

        webSocketService.broadcastToDoctor(doctorId, QueueEventDto.queueUpdated(doctorId, getQueueState(doctorId)));
        webSocketService.sendToPatient(appointment.getPatient().getId(), QueueEventDto.patientCalled(dto));

        notifyNextInLine(doctorId);

        log.info("Next patient called: entry={}, doctor={}", next.getId(), doctorId);

        return dto;
    }

    @Transactional
    public QueueEntryDto startConsultation(UUID entryId) {
        QueueEntry entry = queueEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.QUEUE_ENTRY_NOT_FOUND));

        if (entry.getStatus() != QueueStatus.CALLED) {
            throw new BusinessException(ErrorCode.QUEUE_OPERATION_NOT_ALLOWED, 
                    "Le patient doit d'abord être appelé");
        }

        entry.setStatus(QueueStatus.IN_CONSULTATION);
        entry.setStartedAt(LocalDateTime.now());
        entry = queueEntryRepository.save(entry);

        Appointment appointment = entry.getAppointment();
        appointment.setStatus(AppointmentStatus.IN_PROGRESS);
        appointmentRepository.save(appointment);

        QueueStateDto state = getQueueState(entry.getDoctor().getId());
        webSocketService.broadcastToDoctor(entry.getDoctor().getId(), QueueEventDto.queueUpdated(entry.getDoctor().getId(), state));

        log.info("Consultation started: entry={}", entryId);

        return toDto(entry);
    }

    @Transactional
    public QueueEntryDto completeConsultation(UUID entryId) {
        QueueEntry entry = queueEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.QUEUE_ENTRY_NOT_FOUND));

        if (entry.getStatus() != QueueStatus.IN_CONSULTATION) {
            throw new BusinessException(ErrorCode.QUEUE_OPERATION_NOT_ALLOWED);
        }

        entry.setStatus(QueueStatus.COMPLETED);
        entry.setCompletedAt(LocalDateTime.now());
        entry = queueEntryRepository.save(entry);

        Appointment appointment = entry.getAppointment();
        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointment.setCompletedAt(LocalDateTime.now());
        appointmentRepository.save(appointment);

        queueEntryRepository.decrementPositionsAfter(entry.getDoctor().getId(), entry.getPosition());
        
        QueueStateDto state = getQueueState(entry.getDoctor().getId());
        webSocketService.broadcastToDoctor(entry.getDoctor().getId(), QueueEventDto.queueUpdated(entry.getDoctor().getId(), state));

        log.info("Consultation completed: entry={}", entryId);

        return toDto(entry);
    }

    @Transactional
    public QueueEntryDto skipPatient(UUID entryId) {
        QueueEntry entry = queueEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.QUEUE_ENTRY_NOT_FOUND));

        if (entry.getStatus() != QueueStatus.WAITING && entry.getStatus() != QueueStatus.CALLED) {
            throw new BusinessException(ErrorCode.QUEUE_OPERATION_NOT_ALLOWED);
        }

        entry.setStatus(QueueStatus.SKIPPED);
        entry = queueEntryRepository.save(entry);

        queueEntryRepository.decrementPositionsAfter(entry.getDoctor().getId(), entry.getPosition());

        QueueStateDto state = getQueueState(entry.getDoctor().getId());
        webSocketService.broadcastToDoctor(entry.getDoctor().getId(), QueueEventDto.queueUpdated(entry.getDoctor().getId(), state));

        log.info("Patient skipped: entry={}", entryId);

        return toDto(entry);
    }

    @Transactional(readOnly = true)
    public QueueStateDto getQueueState(UUID doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.DOCTOR_NOT_FOUND));

        List<QueueEntry> activeEntries = queueEntryRepository.findActiveByDoctorId(doctorId);
        
        QueueEntry currentPatient = activeEntries.stream()
                .filter(e -> e.getStatus() == QueueStatus.CALLED || e.getStatus() == QueueStatus.IN_CONSULTATION)
                .findFirst()
                .orElse(null);

        List<QueueEntryDto> waitingList = activeEntries.stream()
                .filter(e -> e.getStatus() == QueueStatus.WAITING)
                .map(this::toDto)
                .toList();

        int avgWait = waitingList.isEmpty() ? 0 : 
                waitingList.size() * doctor.getConsultationDurationMinutes() / waitingList.size();

        return QueueStateDto.builder()
                .doctorId(doctorId)
                .doctorName(doctor.getFullName())
                .totalWaiting(waitingList.size())
                .averageWaitMinutes(avgWait)
                .currentPatient(currentPatient != null ? toDto(currentPatient) : null)
                .waitingList(waitingList)
                .lastUpdated(LocalDateTime.now())
                .build();
    }

    @Transactional(readOnly = true)
    public QueueEntryDto getPatientQueueStatus(UUID patientId) {
        List<QueueEntry> entries = queueEntryRepository.findActiveByPatientId(patientId);
        
        if (entries.isEmpty()) {
            return null;
        }

        QueueEntry entry = entries.get(0);
        QueueEntryDto dto = toDto(entry);
        dto.setPatientsAhead(queueEntryRepository.countWaitingAhead(entry.getDoctor().getId(), entry.getPosition()));
        
        return dto;
    }

    @Transactional(readOnly = true)
    public List<QueueEntryDto> getDoctorQueue(UUID doctorId) {
        return queueEntryRepository.findActiveByDoctorId(doctorId).stream()
                .map(this::toDto)
                .toList();
    }

    private void notifyNextInLine(UUID doctorId) {
        List<QueueEntry> waiting = queueEntryRepository.findActiveByDoctorId(doctorId).stream()
                .filter(e -> e.getStatus() == QueueStatus.WAITING)
                .limit(2)
                .toList();

        if (!waiting.isEmpty()) {
            QueueEntry next = waiting.get(0);
            QueueEntryDto dto = toDto(next);
            webSocketService.sendToPatient(next.getAppointment().getPatient().getId(), 
                    QueueEventDto.yourTurn(dto));
        }
    }

    private QueueEntryDto toDto(QueueEntry entry) {
        QueueEntryDto dto = queueMapper.toDto(entry);
        if (entry.getStatus() == QueueStatus.WAITING) {
            dto.setPatientsAhead(queueEntryRepository.countWaitingAhead(
                    entry.getDoctor().getId(), entry.getPosition()));
        }
        return dto;
    }

}
