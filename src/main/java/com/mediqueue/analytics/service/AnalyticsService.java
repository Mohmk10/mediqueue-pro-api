package com.mediqueue.analytics.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mediqueue.analytics.dto.DailyStatsDto;
import com.mediqueue.analytics.dto.DashboardSummaryDto;
import com.mediqueue.analytics.entity.DailyStats;
import com.mediqueue.analytics.mapper.AnalyticsMapper;
import com.mediqueue.analytics.repository.DailyStatsRepository;
import com.mediqueue.appointment.repository.AppointmentRepository;
import com.mediqueue.common.enums.AppointmentStatus;
import com.mediqueue.common.exception.ErrorCode;
import com.mediqueue.common.exception.ResourceNotFoundException;
import com.mediqueue.noshow.repository.NoShowPredictionRepository;
import com.mediqueue.preconsultation.repository.PreconsultationFormRepository;
import com.mediqueue.queue.repository.QueueEntryRepository;
import com.mediqueue.schedule.service.ScheduleService;
import com.mediqueue.security.entity.User;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.repository.DoctorRepository;
import com.mediqueue.waitlist.repository.WaitlistRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final DailyStatsRepository statsRepository;
    private final AppointmentRepository appointmentRepository;
    private final QueueEntryRepository queueRepository;
    private final DoctorRepository doctorRepository;
    private final ScheduleService scheduleService;
    private final PreconsultationFormRepository preconsultationRepository;
    private final NoShowPredictionRepository predictionRepository;
    private final WaitlistRepository waitlistRepository;
    private final AnalyticsMapper mapper;

    @Transactional(readOnly = true)
    public DashboardSummaryDto getDashboardSummary() {
        Doctor doctor = getCurrentDoctor();
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(7);
        LocalDate monthStart = today.withDayOfMonth(1);

        long todayTotal = appointmentRepository.countByDoctorIdAndDate(doctor.getId(), today);
        long todayCompleted = appointmentRepository.countByDoctorIdAndDateAndStatus(
                doctor.getId(), today, AppointmentStatus.COMPLETED.name());
        long todayNoShows = appointmentRepository.countByDoctorIdAndDateAndStatus(
                doctor.getId(), today, AppointmentStatus.NO_SHOW.name());
        long todayPending = todayTotal - todayCompleted - todayNoShows;

        int queueCount = queueRepository.countWaitingByDoctorId(doctor.getId());
        Double avgWait = queueRepository.getAverageWaitTimeByDoctorId(doctor.getId());

        Long weeklyTotal = statsRepository.sumCompletedByDoctorAndDateRange(
                doctor.getId(), weekStart, today);
        Long weeklyNoShows = statsRepository.sumNoShowsByDoctorAndDateRange(
                doctor.getId(), weekStart, today);

        long pendingForms = preconsultationRepository.countPendingReviewByDoctorId(doctor.getId());
        long highRisk = predictionRepository.findHighRiskByDoctorId(
                doctor.getId(), BigDecimal.valueOf(0.5)).size();
        long waitlistCount = waitlistRepository.countWaitingByDoctorId(doctor.getId());

        return DashboardSummaryDto.builder()
                .date(today)
                .todayAppointments((int) todayTotal)
                .completedToday((int) todayCompleted)
                .pendingToday((int) todayPending)
                .noShowsToday((int) todayNoShows)
                .patientsInQueue(queueCount)
                .avgWaitTimeMinutes(avgWait != null ? BigDecimal.valueOf(avgWait).setScale(1, RoundingMode.HALF_UP) : null)
                .weeklyCompleted(weeklyTotal != null ? weeklyTotal.intValue() : 0)
                .weeklyNoShows(weeklyNoShows != null ? weeklyNoShows.intValue() : 0)
                .pendingPreconsultations((int) pendingForms)
                .highRiskAppointments((int) highRisk)
                .waitlistCount((int) waitlistCount)
                .build();
    }

    @Transactional(readOnly = true)
    public List<DailyStatsDto> getDoctorStats(UUID doctorId, LocalDate startDate, LocalDate endDate) {
        return statsRepository.findByDoctorIdAndDateBetweenOrderByDateAsc(doctorId, startDate, endDate)
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DailyStatsDto> getClinicStats(UUID clinicId, LocalDate startDate, LocalDate endDate) {
        return statsRepository.findByClinicIdAndDateBetweenOrderByDateAsc(clinicId, startDate, endDate)
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public DailyStatsDto getTodayStats() {
        Doctor doctor = getCurrentDoctor();
        LocalDate today = LocalDate.now();

        return statsRepository.findByDoctorIdAndDate(doctor.getId(), today)
                .map(mapper::toDto)
                .orElseGet(() -> calculateDailyStats(doctor.getId(), today));
    }

    @Scheduled(cron = "0 0 23 * * *")
    @Transactional
    public void generateDailyStats() {
        LocalDate today = LocalDate.now();
        List<Doctor> doctors = doctorRepository.findAll();

        for (Doctor doctor : doctors) {
            try {
                DailyStats stats = calculateAndSaveStats(doctor, today);
                log.info("Generated daily stats for doctor {} on {}", doctor.getId(), today);
            } catch (Exception e) {
                log.error("Failed to generate stats for doctor {}: {}", doctor.getId(), e.getMessage());
            }
        }
    }

    private DailyStats calculateAndSaveStats(Doctor doctor, LocalDate date) {
        DailyStats existing = statsRepository.findByDoctorIdAndDate(doctor.getId(), date)
                .orElse(null);

        int totalSlots = scheduleService.getAvailableSlots(doctor.getId(), date).size();
        long bookedSlots = appointmentRepository.countByDoctorIdAndDate(doctor.getId(), date);
        long completed = appointmentRepository.countByDoctorIdAndDateAndStatus(
                doctor.getId(), date, AppointmentStatus.COMPLETED.name());
        long noShows = appointmentRepository.countByDoctorIdAndDateAndStatus(
                doctor.getId(), date, AppointmentStatus.NO_SHOW.name());
        long cancelled = appointmentRepository.countByDoctorIdAndDateAndStatus(
                doctor.getId(), date, AppointmentStatus.CANCELLED.name());

        DailyStats stats = existing != null ? existing : DailyStats.builder()
                .doctor(doctor)
                .clinic(doctor.getClinic())
                .date(date)
                .build();

        stats.setTotalSlots(totalSlots);
        stats.setBookedSlots((int) bookedSlots);
        stats.setCompletedAppointments((int) completed);
        stats.setNoShows((int) noShows);
        stats.setCancellations((int) cancelled);

        return statsRepository.save(stats);
    }

    private DailyStatsDto calculateDailyStats(UUID doctorId, LocalDate date) {
        int totalSlots = scheduleService.getAvailableSlots(doctorId, date).size();
        long bookedSlots = appointmentRepository.countByDoctorIdAndDate(doctorId, date);
        long completed = appointmentRepository.countByDoctorIdAndDateAndStatus(
                doctorId, date, AppointmentStatus.COMPLETED.name());
        long noShows = appointmentRepository.countByDoctorIdAndDateAndStatus(
                doctorId, date, AppointmentStatus.NO_SHOW.name());
        long cancelled = appointmentRepository.countByDoctorIdAndDateAndStatus(
                doctorId, date, AppointmentStatus.CANCELLED.name());

        BigDecimal occupancyRate = totalSlots > 0 
                ? BigDecimal.valueOf((double) bookedSlots / totalSlots * 100).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal noShowRate = bookedSlots > 0 
                ? BigDecimal.valueOf((double) noShows / bookedSlots * 100).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return DailyStatsDto.builder()
                .doctorId(doctorId)
                .date(date)
                .totalSlots(totalSlots)
                .bookedSlots((int) bookedSlots)
                .completedAppointments((int) completed)
                .noShows((int) noShows)
                .cancellations((int) cancelled)
                .occupancyRate(occupancyRate)
                .noShowRate(noShowRate)
                .build();
    }

    private Doctor getCurrentDoctor() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.DOCTOR_NOT_FOUND));
    }

}
