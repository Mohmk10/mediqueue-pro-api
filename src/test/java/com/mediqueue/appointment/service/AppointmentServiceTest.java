package com.mediqueue.appointment.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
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

import com.mediqueue.appointment.dto.AppointmentDto;
import com.mediqueue.appointment.dto.CancelAppointmentRequest;
import com.mediqueue.appointment.dto.CreateAppointmentRequest;
import com.mediqueue.appointment.entity.Appointment;
import com.mediqueue.appointment.mapper.AppointmentMapper;
import com.mediqueue.appointment.repository.AppointmentHistoryRepository;
import com.mediqueue.appointment.repository.AppointmentRepository;
import com.mediqueue.common.enums.AppointmentStatus;
import com.mediqueue.common.enums.AppointmentType;
import com.mediqueue.common.enums.UserRole;
import com.mediqueue.common.exception.BusinessException;
import com.mediqueue.common.exception.ResourceNotFoundException;
import com.mediqueue.schedule.dto.TimeSlotDto;
import com.mediqueue.schedule.service.ScheduleService;
import com.mediqueue.security.entity.User;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.entity.Patient;
import com.mediqueue.user.repository.DoctorRepository;
import com.mediqueue.user.repository.PatientRepository;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private AppointmentHistoryRepository historyRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private ScheduleService scheduleService;

    @Mock
    private AppointmentMapper appointmentMapper;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AppointmentService appointmentService;

    private User testUser;
    private Patient testPatient;
    private Doctor testDoctor;
    private Appointment testAppointment;
    private LocalDateTime futureDateTime;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("patient@test.com")
                .role(UserRole.PATIENT)
                .build();

        testPatient = Patient.builder()
                .id(UUID.randomUUID())
                .user(testUser)
                .firstName("Jean")
                .lastName("Patient")
                .build();

        testDoctor = Doctor.builder()
                .id(UUID.randomUUID())
                .firstName("Dr")
                .lastName("Médecin")
                .speciality("Généraliste")
                .consultationDurationMinutes(30)
                .build();

        futureDateTime = LocalDateTime.now().plusDays(7).withHour(10).withMinute(0);

        testAppointment = Appointment.builder()
                .id(UUID.randomUUID())
                .patient(testPatient)
                .doctor(testDoctor)
                .scheduledAt(futureDateTime)
                .durationMinutes(30)
                .status(AppointmentStatus.SCHEDULED)
                .type(AppointmentType.FIRST_VISIT)
                .build();
    }

    private void setupSecurityContext() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUser);
        SecurityContextHolder.setContext(securityContext);
    }

    @Nested
    @DisplayName("createAppointment")
    class CreateAppointmentTests {

        @Test
        @DisplayName("should create appointment successfully")
        void shouldCreateAppointmentSuccessfully() {
            setupSecurityContext();

            CreateAppointmentRequest request = CreateAppointmentRequest.builder()
                    .doctorId(testDoctor.getId())
                    .scheduledAt(futureDateTime)
                    .type(AppointmentType.FIRST_VISIT)
                    .reason("Consultation générale")
                    .build();

            TimeSlotDto availableSlot = TimeSlotDto.builder()
                    .date(futureDateTime.toLocalDate())
                    .startTime(futureDateTime.toLocalTime())
                    .isAvailable(true)
                    .build();

            when(patientRepository.findByUserId(testUser.getId())).thenReturn(Optional.of(testPatient));
            when(doctorRepository.findById(testDoctor.getId())).thenReturn(Optional.of(testDoctor));
            when(scheduleService.getAvailableSlots(testDoctor.getId(), futureDateTime.toLocalDate()))
                    .thenReturn(List.of(availableSlot));
            when(appointmentRepository.findConflictingAppointments(testDoctor.getId(), futureDateTime))
                    .thenReturn(List.of());
            when(appointmentRepository.save(any(Appointment.class))).thenReturn(testAppointment);
            when(appointmentMapper.toDto(any(Appointment.class))).thenReturn(AppointmentDto.builder()
                    .id(testAppointment.getId())
                    .scheduledAt(futureDateTime)
                    .status(AppointmentStatus.SCHEDULED)
                    .build());

            AppointmentDto result = appointmentService.createAppointment(request);

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo(AppointmentStatus.SCHEDULED);
            verify(appointmentRepository).save(any(Appointment.class));
            verify(historyRepository).save(any());
        }

        @Test
        @DisplayName("should throw exception when slot is not available")
        void shouldThrowExceptionWhenSlotNotAvailable() {
            setupSecurityContext();

            CreateAppointmentRequest request = CreateAppointmentRequest.builder()
                    .doctorId(testDoctor.getId())
                    .scheduledAt(futureDateTime)
                    .build();

            when(patientRepository.findByUserId(testUser.getId())).thenReturn(Optional.of(testPatient));
            when(doctorRepository.findById(testDoctor.getId())).thenReturn(Optional.of(testDoctor));
            when(scheduleService.getAvailableSlots(testDoctor.getId(), futureDateTime.toLocalDate()))
                    .thenReturn(List.of());

            assertThatThrownBy(() -> appointmentService.createAppointment(request))
                    .isInstanceOf(BusinessException.class);
        }

        @Test
        @DisplayName("should throw exception when doctor not found")
        void shouldThrowExceptionWhenDoctorNotFound() {
            setupSecurityContext();

            CreateAppointmentRequest request = CreateAppointmentRequest.builder()
                    .doctorId(UUID.randomUUID())
                    .scheduledAt(futureDateTime)
                    .build();

            when(patientRepository.findByUserId(testUser.getId())).thenReturn(Optional.of(testPatient));
            when(doctorRepository.findById(any())).thenReturn(Optional.empty());

            assertThatThrownBy(() -> appointmentService.createAppointment(request))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("cancelAppointment")
    class CancelAppointmentTests {

        @Test
        @DisplayName("should cancel appointment successfully")
        void shouldCancelAppointmentSuccessfully() {
            setupSecurityContext();

            CancelAppointmentRequest request = CancelAppointmentRequest.builder()
                    .reason("Empêchement")
                    .build();

            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));
            when(appointmentRepository.save(any(Appointment.class))).thenReturn(testAppointment);
            when(appointmentMapper.toDto(any(Appointment.class))).thenReturn(AppointmentDto.builder()
                    .id(testAppointment.getId())
                    .status(AppointmentStatus.CANCELLED)
                    .build());

            AppointmentDto result = appointmentService.cancelAppointment(testAppointment.getId(), request);

            assertThat(result.getStatus()).isEqualTo(AppointmentStatus.CANCELLED);
        }

        @Test
        @DisplayName("should throw exception when appointment already cancelled")
        void shouldThrowExceptionWhenAlreadyCancelled() {
            setupSecurityContext();
            testAppointment.setStatus(AppointmentStatus.CANCELLED);

            CancelAppointmentRequest request = CancelAppointmentRequest.builder()
                    .reason("Empêchement")
                    .build();

            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));

            assertThatThrownBy(() -> appointmentService.cancelAppointment(testAppointment.getId(), request))
                    .isInstanceOf(BusinessException.class);
        }
    }

    @Nested
    @DisplayName("status transitions")
    class StatusTransitionTests {

        @Test
        @DisplayName("should allow SCHEDULED to CONFIRMED transition")
        void shouldAllowScheduledToConfirmed() {
            setupSecurityContext();

            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));
            when(appointmentRepository.save(any(Appointment.class))).thenReturn(testAppointment);
            when(appointmentMapper.toDto(any(Appointment.class))).thenReturn(AppointmentDto.builder()
                    .id(testAppointment.getId())
                    .status(AppointmentStatus.CONFIRMED)
                    .build());

            AppointmentDto result = appointmentService.confirmAppointment(testAppointment.getId());

            assertThat(result.getStatus()).isEqualTo(AppointmentStatus.CONFIRMED);
        }

        @Test
        @DisplayName("should not allow COMPLETED to SCHEDULED transition")
        void shouldNotAllowCompletedToScheduled() {
            setupSecurityContext();
            testAppointment.setStatus(AppointmentStatus.COMPLETED);

            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));

            assertThatThrownBy(() -> appointmentService.confirmAppointment(testAppointment.getId()))
                    .isInstanceOf(BusinessException.class);
        }
    }

}
