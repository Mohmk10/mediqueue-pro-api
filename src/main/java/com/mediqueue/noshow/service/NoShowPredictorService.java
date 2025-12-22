package com.mediqueue.noshow.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mediqueue.appointment.entity.Appointment;
import com.mediqueue.appointment.repository.AppointmentRepository;
import com.mediqueue.common.enums.AppointmentStatus;
import com.mediqueue.common.exception.ErrorCode;
import com.mediqueue.common.exception.ResourceNotFoundException;
import com.mediqueue.noshow.dto.NoShowPredictionDto;
import com.mediqueue.noshow.dto.PatientBehaviorDto;
import com.mediqueue.noshow.entity.NoShowPrediction;
import com.mediqueue.noshow.entity.PatientBehavior;
import com.mediqueue.noshow.mapper.NoShowMapper;
import com.mediqueue.noshow.repository.NoShowPredictionRepository;
import com.mediqueue.noshow.repository.PatientBehaviorRepository;
import com.mediqueue.security.entity.User;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.entity.Patient;
import com.mediqueue.user.repository.DoctorRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class NoShowPredictorService {

    private static final String MODEL_VERSION = "1.0.0-simple";
    private static final BigDecimal HIGH_RISK_THRESHOLD = BigDecimal.valueOf(0.5);

    private final NoShowPredictionRepository predictionRepository;
    private final PatientBehaviorRepository behaviorRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final NoShowMapper mapper;
    private final ObjectMapper objectMapper;

    @Transactional
    public NoShowPredictionDto predictNoShow(UUID appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.APPOINTMENT_NOT_FOUND));

        NoShowPrediction existing = predictionRepository.findByAppointmentId(appointmentId).orElse(null);
        if (existing != null) {
            return mapper.toDto(existing);
        }

        Patient patient = appointment.getPatient();
        PatientBehavior behavior = getOrCreateBehavior(patient);

        Map<String, Object> factors = new HashMap<>();
        BigDecimal riskScore = calculateRiskScore(appointment, behavior, factors);

        NoShowPrediction prediction = NoShowPrediction.builder()
                .appointment(appointment)
                .riskScore(riskScore)
                .riskLevel(NoShowPrediction.calculateRiskLevel(riskScore))
                .factors(serializeFactors(factors))
                .modelVersion(MODEL_VERSION)
                .predictedAt(LocalDateTime.now())
                .build();

        prediction = predictionRepository.save(prediction);
        log.info("No-show prediction created for appointment {}: score={}, level={}", 
                appointmentId, riskScore, prediction.getRiskLevel());

        return mapper.toDto(prediction);
    }

    @Transactional(readOnly = true)
    public NoShowPredictionDto getPrediction(UUID appointmentId) {
        NoShowPrediction prediction = predictionRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.APPOINTMENT_NOT_FOUND));
        return mapper.toDto(prediction);
    }

    @Transactional(readOnly = true)
    public List<NoShowPredictionDto> getHighRiskAppointments() {
        Doctor doctor = getCurrentDoctor();
        return predictionRepository.findHighRiskByDoctorId(doctor.getId(), HIGH_RISK_THRESHOLD).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public PatientBehaviorDto getPatientBehavior(UUID patientId) {
        PatientBehavior behavior = behaviorRepository.findByPatientId(patientId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PATIENT_NOT_FOUND));
        return mapper.toDto(behavior);
    }

    @Transactional
    public void updateBehaviorOnAppointmentComplete(UUID appointmentId, AppointmentStatus status) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.APPOINTMENT_NOT_FOUND));

        PatientBehavior behavior = getOrCreateBehavior(appointment.getPatient());

        switch (status) {
            case COMPLETED -> behavior.incrementCompletedAppointments();
            case NO_SHOW -> behavior.incrementNoShows();
            case CANCELLED -> {
                boolean isLastMinute = appointment.getScheduledAt()
                        .minusHours(24)
                        .isBefore(LocalDateTime.now());
                behavior.incrementCancellations(isLastMinute);
            }
            default -> { }
        }

        behaviorRepository.save(behavior);

        predictionRepository.findByAppointmentId(appointmentId)
                .ifPresent(prediction -> {
                    prediction.setActualOutcome(status);
                    predictionRepository.save(prediction);
                });

        log.info("Patient behavior updated for appointment {} with status {}", appointmentId, status);
    }

    @Transactional(readOnly = true)
    public BigDecimal getModelAccuracy() {
        BigDecimal accuracy = predictionRepository.getAccuracyRate();
        return accuracy != null ? accuracy : BigDecimal.ZERO;
    }

    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void evaluatePastPredictions() {
        List<NoShowPrediction> pending = predictionRepository
                .findPendingEvaluation(LocalDateTime.now().minusHours(2));

        for (NoShowPrediction prediction : pending) {
            AppointmentStatus actualStatus = prediction.getAppointment().getStatus();
            if (actualStatus == AppointmentStatus.COMPLETED || 
                actualStatus == AppointmentStatus.NO_SHOW ||
                actualStatus == AppointmentStatus.CANCELLED) {
                prediction.setActualOutcome(actualStatus);
                predictionRepository.save(prediction);
            }
        }

        log.info("Evaluated {} past predictions", pending.size());
    }

    private BigDecimal calculateRiskScore(Appointment appointment, PatientBehavior behavior, 
                                          Map<String, Object> factors) {
        double score = 0.0;

        double noShowRate = behavior.getTotalAppointments() > 0 
                ? (double) behavior.getNoShows() / behavior.getTotalAppointments() 
                : 0.0;
        score += noShowRate * 0.4;
        factors.put("historicalNoShowRate", noShowRate);

        double reliabilityFactor = 1.0 - behavior.getReliabilityScore().doubleValue();
        score += reliabilityFactor * 0.2;
        factors.put("reliabilityScore", behavior.getReliabilityScore());

        DayOfWeek dayOfWeek = appointment.getScheduledAt().getDayOfWeek();
        double dayFactor = switch (dayOfWeek) {
            case MONDAY -> 0.15;
            case FRIDAY -> 0.12;
            case SATURDAY, SUNDAY -> 0.08;
            default -> 0.05;
        };
        score += dayFactor;
        factors.put("dayOfWeek", dayOfWeek.toString());
        factors.put("dayFactor", dayFactor);

        LocalTime appointmentTime = appointment.getScheduledAt().toLocalTime();
        double timeFactor = 0.0;
        if (appointmentTime.isBefore(LocalTime.of(9, 0))) {
            timeFactor = 0.1;
        } else if (appointmentTime.isAfter(LocalTime.of(17, 0))) {
            timeFactor = 0.08;
        }
        score += timeFactor;
        factors.put("appointmentTime", appointmentTime.toString());
        factors.put("timeFactor", timeFactor);

        if (behavior.getLastNoShowDate() != null) {
            long daysSinceLastNoShow = java.time.temporal.ChronoUnit.DAYS
                    .between(behavior.getLastNoShowDate(), java.time.LocalDate.now());
            if (daysSinceLastNoShow < 30) {
                score += 0.15;
                factors.put("recentNoShow", true);
                factors.put("daysSinceLastNoShow", daysSinceLastNoShow);
            }
        }

        score = Math.max(0, Math.min(1, score));

        return BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP);
    }

    private PatientBehavior getOrCreateBehavior(Patient patient) {
        return behaviorRepository.findByPatientId(patient.getId())
                .orElseGet(() -> {
                    PatientBehavior newBehavior = PatientBehavior.createForPatient(patient);
                    return behaviorRepository.save(newBehavior);
                });
    }

    private String serializeFactors(Map<String, Object> factors) {
        try {
            return objectMapper.writeValueAsString(factors);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize factors", e);
            return "{}";
        }
    }

    private Doctor getCurrentDoctor() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.DOCTOR_NOT_FOUND));
    }

}
