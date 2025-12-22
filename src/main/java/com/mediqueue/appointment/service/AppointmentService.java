package com.mediqueue.appointment.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mediqueue.appointment.dto.AppointmentDto;
import com.mediqueue.appointment.dto.AppointmentHistoryDto;
import com.mediqueue.appointment.dto.CancelAppointmentRequest;
import com.mediqueue.appointment.dto.ChangeStatusRequest;
import com.mediqueue.appointment.dto.CreateAppointmentRequest;
import com.mediqueue.appointment.dto.UpdateAppointmentRequest;
import com.mediqueue.appointment.entity.Appointment;
import com.mediqueue.appointment.entity.AppointmentHistory;
import com.mediqueue.appointment.mapper.AppointmentMapper;
import com.mediqueue.appointment.repository.AppointmentHistoryRepository;
import com.mediqueue.appointment.repository.AppointmentRepository;
import com.mediqueue.common.dto.PageResponse;
import com.mediqueue.common.enums.AppointmentStatus;
import com.mediqueue.common.exception.BusinessException;
import com.mediqueue.common.exception.ErrorCode;
import com.mediqueue.common.exception.ResourceNotFoundException;
import com.mediqueue.schedule.dto.TimeSlotDto;
import com.mediqueue.schedule.service.ScheduleService;
import com.mediqueue.security.entity.User;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.entity.Patient;
import com.mediqueue.user.repository.DoctorRepository;
import com.mediqueue.user.repository.PatientRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final AppointmentHistoryRepository historyRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final ScheduleService scheduleService;
    private final AppointmentMapper appointmentMapper;

    @Transactional
    public AppointmentDto createAppointment(CreateAppointmentRequest request) {
        User currentUser = getCurrentUser();
        Patient patient = patientRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PATIENT_NOT_FOUND));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.DOCTOR_NOT_FOUND));

        validateAppointmentSlot(doctor, request.getScheduledAt());

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .clinic(doctor.getClinic())
                .scheduledAt(request.getScheduledAt())
                .durationMinutes(doctor.getConsultationDurationMinutes())
                .type(request.getType())
                .reason(request.getReason())
                .status(AppointmentStatus.SCHEDULED)
                .build();

        appointment = appointmentRepository.save(appointment);

        saveHistory(appointment, null, AppointmentStatus.SCHEDULED, currentUser, "Rendez-vous créé");

        log.info("Appointment created: {} for patient {} with doctor {}", 
                appointment.getId(), patient.getId(), doctor.getId());

        return appointmentMapper.toDto(appointment);
    }

    @Transactional(readOnly = true)
    public AppointmentDto getAppointmentById(UUID id) {
        Appointment appointment = findAppointmentById(id);
        return appointmentMapper.toDto(appointment);
    }

    @Transactional(readOnly = true)
    public PageResponse<AppointmentDto> getMyAppointments(Pageable pageable) {
        User currentUser = getCurrentUser();
        Patient patient = patientRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PATIENT_NOT_FOUND));

        Page<AppointmentDto> page = appointmentRepository
                .findByPatientIdOrderByScheduledAtDesc(patient.getId(), pageable)
                .map(appointmentMapper::toDto);

        return PageResponse.of(page);
    }

    @Transactional(readOnly = true)
    public List<AppointmentDto> getMyUpcomingAppointments() {
        User currentUser = getCurrentUser();
        Patient patient = patientRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PATIENT_NOT_FOUND));

        return appointmentRepository.findUpcomingByPatientId(patient.getId(), LocalDateTime.now())
                .stream()
                .map(appointmentMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<AppointmentDto> getDoctorAppointments(UUID doctorId, Pageable pageable) {
        Page<AppointmentDto> page = appointmentRepository
                .findByDoctorIdOrderByScheduledAtDesc(doctorId, pageable)
                .map(appointmentMapper::toDto);

        return PageResponse.of(page);
    }

    @Transactional(readOnly = true)
    public List<AppointmentDto> getDoctorDailyAppointments(UUID doctorId, LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        return appointmentRepository.findByDoctorIdAndDate(doctorId, startOfDay)
                .stream()
                .map(appointmentMapper::toDto)
                .toList();
    }

    @Transactional
    public AppointmentDto updateAppointment(UUID id, UpdateAppointmentRequest request) {
        Appointment appointment = findAppointmentById(id);
        User currentUser = getCurrentUser();

        if (!appointment.isModifiable()) {
            throw new BusinessException(ErrorCode.APPOINTMENT_CANNOT_MODIFY);
        }

        if (request.getScheduledAt() != null && !request.getScheduledAt().equals(appointment.getScheduledAt())) {
            validateAppointmentSlot(appointment.getDoctor(), request.getScheduledAt());
        }

        appointmentMapper.updateEntity(request, appointment);
        appointment = appointmentRepository.save(appointment);

        saveHistory(appointment, appointment.getStatus(), appointment.getStatus(), 
                currentUser, "Rendez-vous modifié");

        log.info("Appointment updated: {}", id);
        return appointmentMapper.toDto(appointment);
    }

    @Transactional
    public AppointmentDto cancelAppointment(UUID id, CancelAppointmentRequest request) {
        Appointment appointment = findAppointmentById(id);
        User currentUser = getCurrentUser();

        if (!appointment.isCancellable()) {
            throw new BusinessException(ErrorCode.APPOINTMENT_ALREADY_CANCELLED);
        }

        AppointmentStatus oldStatus = appointment.getStatus();
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancelledAt(LocalDateTime.now());
        appointment.setCancelledBy(currentUser);
        appointment.setCancellationReason(request.getReason());

        appointment = appointmentRepository.save(appointment);

        saveHistory(appointment, oldStatus, AppointmentStatus.CANCELLED, 
                currentUser, request.getReason());

        log.info("Appointment cancelled: {}", id);
        return appointmentMapper.toDto(appointment);
    }

    @Transactional
    public AppointmentDto changeStatus(UUID id, ChangeStatusRequest request) {
        Appointment appointment = findAppointmentById(id);
        User currentUser = getCurrentUser();

        validateStatusTransition(appointment.getStatus(), request.getStatus());

        AppointmentStatus oldStatus = appointment.getStatus();
        appointment.setStatus(request.getStatus());

        if (request.getStatus() == AppointmentStatus.COMPLETED) {
            appointment.setCompletedAt(LocalDateTime.now());
        }

        appointment = appointmentRepository.save(appointment);

        saveHistory(appointment, oldStatus, request.getStatus(), 
                currentUser, request.getReason());

        log.info("Appointment status changed: {} from {} to {}", 
                id, oldStatus, request.getStatus());
        return appointmentMapper.toDto(appointment);
    }

    @Transactional
    public AppointmentDto confirmAppointment(UUID id) {
        ChangeStatusRequest request = ChangeStatusRequest.builder()
                .status(AppointmentStatus.CONFIRMED)
                .reason("Confirmé par le patient")
                .build();
        return changeStatus(id, request);
    }

    @Transactional
    public AppointmentDto checkInAppointment(UUID id) {
        ChangeStatusRequest request = ChangeStatusRequest.builder()
                .status(AppointmentStatus.CHECKED_IN)
                .reason("Patient arrivé")
                .build();
        return changeStatus(id, request);
    }

    @Transactional
    public AppointmentDto startAppointment(UUID id) {
        ChangeStatusRequest request = ChangeStatusRequest.builder()
                .status(AppointmentStatus.IN_PROGRESS)
                .reason("Consultation démarrée")
                .build();
        return changeStatus(id, request);
    }

    @Transactional
    public AppointmentDto completeAppointment(UUID id, String notes) {
        Appointment appointment = findAppointmentById(id);
        User currentUser = getCurrentUser();

        validateStatusTransition(appointment.getStatus(), AppointmentStatus.COMPLETED);

        AppointmentStatus oldStatus = appointment.getStatus();
        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointment.setCompletedAt(LocalDateTime.now());
        if (notes != null) {
            appointment.setNotes(notes);
        }

        appointment = appointmentRepository.save(appointment);

        saveHistory(appointment, oldStatus, AppointmentStatus.COMPLETED, 
                currentUser, "Consultation terminée");

        log.info("Appointment completed: {}", id);
        return appointmentMapper.toDto(appointment);
    }

    @Transactional
    public AppointmentDto markAsNoShow(UUID id) {
        ChangeStatusRequest request = ChangeStatusRequest.builder()
                .status(AppointmentStatus.NO_SHOW)
                .reason("Patient absent")
                .build();
        return changeStatus(id, request);
    }

    @Transactional(readOnly = true)
    public List<AppointmentHistoryDto> getAppointmentHistory(UUID appointmentId) {
        return historyRepository.findByAppointmentIdOrderByCreatedAtAsc(appointmentId)
                .stream()
                .map(appointmentMapper::toHistoryDto)
                .toList();
    }

    private void validateAppointmentSlot(Doctor doctor, LocalDateTime scheduledAt) {
        if (scheduledAt.isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.APPOINTMENT_IN_PAST);
        }

        LocalDate date = scheduledAt.toLocalDate();
        LocalTime time = scheduledAt.toLocalTime();

        List<TimeSlotDto> availableSlots = scheduleService.getAvailableSlots(doctor.getId(), date);

        boolean isSlotAvailable = availableSlots.stream()
                .anyMatch(slot -> slot.getStartTime().equals(time) && slot.getIsAvailable());

        if (!isSlotAvailable) {
            throw new BusinessException(ErrorCode.APPOINTMENT_SLOT_UNAVAILABLE);
        }

        List<Appointment> conflicting = appointmentRepository
                .findConflictingAppointments(doctor.getId(), scheduledAt);

        if (!conflicting.isEmpty()) {
            throw new BusinessException(ErrorCode.APPOINTMENT_SLOT_UNAVAILABLE);
        }
    }

    private void validateStatusTransition(AppointmentStatus current, AppointmentStatus next) {
        boolean valid = switch (current) {
            case SCHEDULED -> next == AppointmentStatus.CONFIRMED || 
                              next == AppointmentStatus.CANCELLED ||
                              next == AppointmentStatus.NO_SHOW;
            case CONFIRMED -> next == AppointmentStatus.CHECKED_IN || 
                              next == AppointmentStatus.CANCELLED ||
                              next == AppointmentStatus.NO_SHOW;
            case CHECKED_IN -> next == AppointmentStatus.IN_QUEUE || 
                               next == AppointmentStatus.IN_PROGRESS ||
                               next == AppointmentStatus.NO_SHOW;
            case IN_QUEUE -> next == AppointmentStatus.IN_PROGRESS ||
                             next == AppointmentStatus.NO_SHOW;
            case IN_PROGRESS -> next == AppointmentStatus.COMPLETED;
            case COMPLETED, NO_SHOW, CANCELLED -> false;
        };

        if (!valid) {
            throw new BusinessException(ErrorCode.APPOINTMENT_CANNOT_MODIFY, 
                    String.format("Transition de %s vers %s non autorisée", current, next));
        }
    }

    private void saveHistory(Appointment appointment, AppointmentStatus oldStatus, 
                            AppointmentStatus newStatus, User changedBy, String reason) {
        AppointmentHistory history = AppointmentHistory.create(
                appointment, oldStatus, newStatus, changedBy, reason);
        historyRepository.save(history);
    }

    private Appointment findAppointmentById(UUID id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.APPOINTMENT_NOT_FOUND));
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

}
