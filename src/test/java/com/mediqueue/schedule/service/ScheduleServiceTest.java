package com.mediqueue.schedule.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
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

import com.mediqueue.common.enums.DayOfWeek;
import com.mediqueue.common.enums.UserRole;
import com.mediqueue.common.exception.DuplicateResourceException;
import com.mediqueue.common.exception.ValidationException;
import com.mediqueue.schedule.dto.CreateWorkingHoursRequest;
import com.mediqueue.schedule.dto.DailyScheduleDto;
import com.mediqueue.schedule.dto.WorkingHoursDto;
import com.mediqueue.schedule.entity.WorkingHours;
import com.mediqueue.schedule.mapper.ScheduleMapper;
import com.mediqueue.schedule.repository.ExceptionalSlotRepository;
import com.mediqueue.schedule.repository.HolidayRepository;
import com.mediqueue.schedule.repository.WorkingHoursRepository;
import com.mediqueue.security.entity.User;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.repository.DoctorRepository;

@ExtendWith(MockitoExtension.class)
class ScheduleServiceTest {

    @Mock
    private WorkingHoursRepository workingHoursRepository;

    @Mock
    private HolidayRepository holidayRepository;

    @Mock
    private ExceptionalSlotRepository exceptionalSlotRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private ScheduleMapper scheduleMapper;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private ScheduleService scheduleService;

    private User testUser;
    private Doctor testDoctor;
    private WorkingHours testWorkingHours;
    private CreateWorkingHoursRequest createRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("doctor@test.com")
                .role(UserRole.DOCTOR)
                .build();

        testDoctor = Doctor.builder()
                .id(UUID.randomUUID())
                .user(testUser)
                .firstName("Jean")
                .lastName("Dupont")
                .speciality("Généraliste")
                .licenseNumber("MED123")
                .consultationDurationMinutes(30)
                .build();

        testWorkingHours = WorkingHours.builder()
                .id(UUID.randomUUID())
                .doctor(testDoctor)
                .dayOfWeek(DayOfWeek.MONDAY)
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(17, 0))
                .breakStart(LocalTime.of(12, 0))
                .breakEnd(LocalTime.of(13, 0))
                .slotDurationMinutes(30)
                .isActive(true)
                .build();

        createRequest = CreateWorkingHoursRequest.builder()
                .dayOfWeek(DayOfWeek.MONDAY)
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(17, 0))
                .breakStart(LocalTime.of(12, 0))
                .breakEnd(LocalTime.of(13, 0))
                .slotDurationMinutes(30)
                .build();
    }

    private void setupSecurityContext() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUser);
        SecurityContextHolder.setContext(securityContext);
        when(doctorRepository.findByUserId(testUser.getId())).thenReturn(Optional.of(testDoctor));
    }

    @Nested
    @DisplayName("createWorkingHours")
    class CreateWorkingHoursTests {

        @Test
        @DisplayName("should create working hours successfully")
        void shouldCreateWorkingHoursSuccessfully() {
            setupSecurityContext();
            when(workingHoursRepository.existsByDoctorIdAndDayOfWeek(testDoctor.getId(), DayOfWeek.MONDAY))
                    .thenReturn(false);
            when(scheduleMapper.toEntity(createRequest)).thenReturn(testWorkingHours);
            when(workingHoursRepository.save(any(WorkingHours.class))).thenReturn(testWorkingHours);
            when(scheduleMapper.toDto(testWorkingHours)).thenReturn(WorkingHoursDto.builder()
                    .id(testWorkingHours.getId())
                    .dayOfWeek(DayOfWeek.MONDAY)
                    .startTime(LocalTime.of(8, 0))
                    .endTime(LocalTime.of(17, 0))
                    .build());

            WorkingHoursDto result = scheduleService.createWorkingHours(createRequest);

            assertThat(result).isNotNull();
            assertThat(result.getDayOfWeek()).isEqualTo(DayOfWeek.MONDAY);
        }

        @Test
        @DisplayName("should throw exception when working hours already exist")
        void shouldThrowExceptionWhenWorkingHoursExist() {
            setupSecurityContext();
            when(workingHoursRepository.existsByDoctorIdAndDayOfWeek(testDoctor.getId(), DayOfWeek.MONDAY))
                    .thenReturn(true);

            assertThatThrownBy(() -> scheduleService.createWorkingHours(createRequest))
                    .isInstanceOf(DuplicateResourceException.class);
        }

        @Test
        @DisplayName("should throw exception when end time is before start time")
        void shouldThrowExceptionWhenEndTimeBeforeStartTime() {
            setupSecurityContext();
            createRequest.setEndTime(LocalTime.of(7, 0));

            assertThatThrownBy(() -> scheduleService.createWorkingHours(createRequest))
                    .isInstanceOf(ValidationException.class);
        }
    }

    @Nested
    @DisplayName("getDailySchedule")
    class GetDailyScheduleTests {

        @Test
        @DisplayName("should return daily schedule with slots")
        void shouldReturnDailyScheduleWithSlots() {
            LocalDate date = LocalDate.of(2025, 12, 22);
            when(doctorRepository.findById(testDoctor.getId())).thenReturn(Optional.of(testDoctor));
            when(holidayRepository.findByDoctorIdAndDate(testDoctor.getId(), date)).thenReturn(Optional.empty());
            when(workingHoursRepository.findActiveByDoctorIdAndDayOfWeek(testDoctor.getId(), DayOfWeek.MONDAY))
                    .thenReturn(Optional.of(testWorkingHours));
            when(exceptionalSlotRepository.findBlockedByDoctorIdAndDate(testDoctor.getId(), date))
                    .thenReturn(List.of());
            when(exceptionalSlotRepository.findAvailableByDoctorIdAndDate(testDoctor.getId(), date))
                    .thenReturn(List.of());
            when(scheduleMapper.toDto(testWorkingHours)).thenReturn(WorkingHoursDto.builder()
                    .startTime(LocalTime.of(8, 0))
                    .endTime(LocalTime.of(17, 0))
                    .build());

            DailyScheduleDto result = scheduleService.getDailySchedule(testDoctor.getId(), date);

            assertThat(result).isNotNull();
            assertThat(result.getIsWorkingDay()).isTrue();
            assertThat(result.getIsHoliday()).isFalse();
            assertThat(result.getAvailableSlots()).isNotEmpty();
        }

        @Test
        @DisplayName("should return empty schedule on holiday")
        void shouldReturnEmptyScheduleOnHoliday() {
            LocalDate date = LocalDate.of(2025, 12, 25);
            when(doctorRepository.findById(testDoctor.getId())).thenReturn(Optional.of(testDoctor));
            
            com.mediqueue.schedule.entity.Holiday holiday = com.mediqueue.schedule.entity.Holiday.builder()
                    .date(date)
                    .isFullDay(true)
                    .reason("Noël")
                    .build();
            when(holidayRepository.findByDoctorIdAndDate(testDoctor.getId(), date))
                    .thenReturn(Optional.of(holiday));

            DailyScheduleDto result = scheduleService.getDailySchedule(testDoctor.getId(), date);

            assertThat(result).isNotNull();
            assertThat(result.getIsWorkingDay()).isFalse();
            assertThat(result.getIsHoliday()).isTrue();
            assertThat(result.getHolidayReason()).isEqualTo("Noël");
            assertThat(result.getAvailableSlots()).isEmpty();
        }
    }

}
