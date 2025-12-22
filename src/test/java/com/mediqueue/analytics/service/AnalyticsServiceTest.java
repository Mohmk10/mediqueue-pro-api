package com.mediqueue.analytics.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.mediqueue.analytics.dto.DailyStatsDto;
import com.mediqueue.analytics.dto.DashboardSummaryDto;
import com.mediqueue.analytics.entity.DailyStats;
import com.mediqueue.analytics.mapper.AnalyticsMapper;
import com.mediqueue.analytics.repository.DailyStatsRepository;
import com.mediqueue.appointment.repository.AppointmentRepository;
import com.mediqueue.clinic.entity.Clinic;
import com.mediqueue.common.enums.UserRole;
import com.mediqueue.noshow.repository.NoShowPredictionRepository;
import com.mediqueue.preconsultation.repository.PreconsultationFormRepository;
import com.mediqueue.queue.repository.QueueEntryRepository;
import com.mediqueue.schedule.dto.TimeSlotDto;
import com.mediqueue.schedule.service.ScheduleService;
import com.mediqueue.security.entity.User;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.repository.DoctorRepository;
import com.mediqueue.waitlist.repository.WaitlistRepository;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private DailyStatsRepository statsRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private QueueEntryRepository queueRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private ScheduleService scheduleService;

    @Mock
    private PreconsultationFormRepository preconsultationRepository;

    @Mock
    private NoShowPredictionRepository predictionRepository;

    @Mock
    private WaitlistRepository waitlistRepository;

    @Mock
    private AnalyticsMapper mapper;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AnalyticsService analyticsService;

    private User testUser;
    private Doctor testDoctor;
    private Clinic testClinic;
    private DailyStats testStats;
    private DailyStatsDto testStatsDto;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("doctor@test.com")
                .role(UserRole.DOCTOR)
                .build();

        testClinic = Clinic.builder()
                .id(UUID.randomUUID())
                .name("Clinique Test")
                .build();

        testDoctor = Doctor.builder()
                .id(UUID.randomUUID())
                .user(testUser)
                .firstName("Dr")
                .lastName("Martin")
                .speciality("Généraliste")
                .clinic(testClinic)
                .build();

        testStats = DailyStats.builder()
                .id(UUID.randomUUID())
                .doctor(testDoctor)
                .clinic(testClinic)
                .date(LocalDate.now())
                .totalSlots(20)
                .bookedSlots(15)
                .completedAppointments(12)
                .noShows(2)
                .cancellations(1)
                .build();

        testStatsDto = DailyStatsDto.builder()
                .doctorId(testDoctor.getId())
                .date(LocalDate.now())
                .totalSlots(20)
                .bookedSlots(15)
                .completedAppointments(12)
                .noShows(2)
                .cancellations(1)
                .occupancyRate(BigDecimal.valueOf(75.00))
                .noShowRate(BigDecimal.valueOf(13.33))
                .build();
    }

    private void setupSecurityContext() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUser);
        SecurityContextHolder.setContext(securityContext);
    }

    @Nested
    @DisplayName("getDashboardSummary")
    class GetDashboardSummaryTests {

        @Test
        @DisplayName("should return dashboard summary")
        void shouldReturnDashboardSummary() {
            setupSecurityContext();

            when(doctorRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testDoctor));
            when(appointmentRepository.countByDoctorIdAndDate(any(), any())).thenReturn(15L);
            when(appointmentRepository.countByDoctorIdAndDateAndStatus(any(), any(), any()))
                    .thenReturn(10L).thenReturn(2L);
            when(queueRepository.countWaitingByDoctorId(any())).thenReturn(3);
            when(queueRepository.getAverageWaitTimeByDoctorId(any())).thenReturn(15.5);
            when(statsRepository.sumCompletedByDoctorAndDateRange(any(), any(), any())).thenReturn(50L);
            when(statsRepository.sumNoShowsByDoctorAndDateRange(any(), any(), any())).thenReturn(5L);
            when(preconsultationRepository.countPendingReviewByDoctorId(any())).thenReturn(2L);
            when(predictionRepository.findHighRiskByDoctorId(any(), any())).thenReturn(List.of());
            when(waitlistRepository.countWaitingByDoctorId(any())).thenReturn(4L);

            DashboardSummaryDto result = analyticsService.getDashboardSummary();

            assertThat(result).isNotNull();
            assertThat(result.getTodayAppointments()).isEqualTo(15);
            assertThat(result.getPatientsInQueue()).isEqualTo(3);
            assertThat(result.getWeeklyCompleted()).isEqualTo(50);
        }

        @Test
        @DisplayName("should handle null average wait time")
        void shouldHandleNullAverageWaitTime() {
            setupSecurityContext();

            when(doctorRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testDoctor));
            when(appointmentRepository.countByDoctorIdAndDate(any(), any())).thenReturn(0L);
            when(appointmentRepository.countByDoctorIdAndDateAndStatus(any(), any(), any()))
                    .thenReturn(0L);
            when(queueRepository.countWaitingByDoctorId(any())).thenReturn(0);
            when(queueRepository.getAverageWaitTimeByDoctorId(any())).thenReturn(null);
            when(statsRepository.sumCompletedByDoctorAndDateRange(any(), any(), any())).thenReturn(null);
            when(statsRepository.sumNoShowsByDoctorAndDateRange(any(), any(), any())).thenReturn(null);
            when(preconsultationRepository.countPendingReviewByDoctorId(any())).thenReturn(0L);
            when(predictionRepository.findHighRiskByDoctorId(any(), any())).thenReturn(List.of());
            when(waitlistRepository.countWaitingByDoctorId(any())).thenReturn(0L);

            DashboardSummaryDto result = analyticsService.getDashboardSummary();

            assertThat(result.getAvgWaitTimeMinutes()).isNull();
            assertThat(result.getWeeklyCompleted()).isEqualTo(0);
        }
    }

    @Nested
    @DisplayName("getDoctorStats")
    class GetDoctorStatsTests {

        @Test
        @DisplayName("should return doctor stats for date range")
        void shouldReturnDoctorStatsForDateRange() {
            LocalDate startDate = LocalDate.now().minusDays(7);
            LocalDate endDate = LocalDate.now();

            when(statsRepository.findByDoctorIdAndDateBetweenOrderByDateAsc(
                    testDoctor.getId(), startDate, endDate))
                    .thenReturn(List.of(testStats));
            when(mapper.toDto(testStats)).thenReturn(testStatsDto);

            List<DailyStatsDto> result = analyticsService.getDoctorStats(
                    testDoctor.getId(), startDate, endDate);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getCompletedAppointments()).isEqualTo(12);
        }
    }

    @Nested
    @DisplayName("getClinicStats")
    class GetClinicStatsTests {

        @Test
        @DisplayName("should return clinic stats for date range")
        void shouldReturnClinicStatsForDateRange() {
            LocalDate startDate = LocalDate.now().minusDays(7);
            LocalDate endDate = LocalDate.now();

            when(statsRepository.findByClinicIdAndDateBetweenOrderByDateAsc(
                    testClinic.getId(), startDate, endDate))
                    .thenReturn(List.of(testStats));
            when(mapper.toDto(testStats)).thenReturn(testStatsDto);

            List<DailyStatsDto> result = analyticsService.getClinicStats(
                    testClinic.getId(), startDate, endDate);

            assertThat(result).hasSize(1);
        }
    }

    @Nested
    @DisplayName("getTodayStats")
    class GetTodayStatsTests {

        @Test
        @DisplayName("should return existing stats when found")
        void shouldReturnExistingStatsWhenFound() {
            setupSecurityContext();

            when(doctorRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testDoctor));
            when(statsRepository.findByDoctorIdAndDate(testDoctor.getId(), LocalDate.now()))
                    .thenReturn(Optional.of(testStats));
            when(mapper.toDto(testStats)).thenReturn(testStatsDto);

            DailyStatsDto result = analyticsService.getTodayStats();

            assertThat(result).isNotNull();
            assertThat(result.getCompletedAppointments()).isEqualTo(12);
        }

        @Test
        @DisplayName("should calculate stats when not found")
        void shouldCalculateStatsWhenNotFound() {
            setupSecurityContext();

            TimeSlotDto slot = TimeSlotDto.builder()
                    .date(LocalDate.now())
                    .isAvailable(true)
                    .build();

            when(doctorRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testDoctor));
            when(statsRepository.findByDoctorIdAndDate(testDoctor.getId(), LocalDate.now()))
                    .thenReturn(Optional.empty());
            when(scheduleService.getAvailableSlots(testDoctor.getId(), LocalDate.now()))
                    .thenReturn(List.of(slot, slot, slot));
            when(appointmentRepository.countByDoctorIdAndDate(any(), any())).thenReturn(2L);
            when(appointmentRepository.countByDoctorIdAndDateAndStatus(any(), any(), any()))
                    .thenReturn(1L).thenReturn(0L).thenReturn(0L);

            DailyStatsDto result = analyticsService.getTodayStats();

            assertThat(result).isNotNull();
            assertThat(result.getTotalSlots()).isEqualTo(3);
            assertThat(result.getBookedSlots()).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("generateDailyStats")
    class GenerateDailyStatsTests {

        @Test
        @DisplayName("should generate stats for all doctors")
        void shouldGenerateStatsForAllDoctors() {
            TimeSlotDto slot = TimeSlotDto.builder()
                    .date(LocalDate.now())
                    .isAvailable(true)
                    .build();

            when(doctorRepository.findAll()).thenReturn(List.of(testDoctor));
            when(statsRepository.findByDoctorIdAndDate(any(), any()))
                    .thenReturn(Optional.empty());
            when(scheduleService.getAvailableSlots(any(), any()))
                    .thenReturn(List.of(slot));
            when(appointmentRepository.countByDoctorIdAndDate(any(), any())).thenReturn(1L);
            when(appointmentRepository.countByDoctorIdAndDateAndStatus(any(), any(), any()))
                    .thenReturn(1L);
            when(statsRepository.save(any(DailyStats.class))).thenReturn(testStats);

            analyticsService.generateDailyStats();

            verify(statsRepository).save(any(DailyStats.class));
        }

        @Test
        @DisplayName("should update existing stats")
        void shouldUpdateExistingStats() {
            TimeSlotDto slot = TimeSlotDto.builder()
                    .date(LocalDate.now())
                    .isAvailable(true)
                    .build();

            when(doctorRepository.findAll()).thenReturn(List.of(testDoctor));
            when(statsRepository.findByDoctorIdAndDate(any(), any()))
                    .thenReturn(Optional.of(testStats));
            when(scheduleService.getAvailableSlots(any(), any()))
                    .thenReturn(List.of(slot));
            when(appointmentRepository.countByDoctorIdAndDate(any(), any())).thenReturn(1L);
            when(appointmentRepository.countByDoctorIdAndDateAndStatus(any(), any(), any()))
                    .thenReturn(1L);
            when(statsRepository.save(any(DailyStats.class))).thenReturn(testStats);

            analyticsService.generateDailyStats();

            verify(statsRepository).save(testStats);
        }

        @Test
        @DisplayName("should handle exceptions gracefully")
        void shouldHandleExceptionsGracefully() {
            when(doctorRepository.findAll()).thenReturn(List.of(testDoctor));
            when(statsRepository.findByDoctorIdAndDate(any(), any()))
                    .thenThrow(new RuntimeException("Database error"));

            analyticsService.generateDailyStats();
        }
    }

}
