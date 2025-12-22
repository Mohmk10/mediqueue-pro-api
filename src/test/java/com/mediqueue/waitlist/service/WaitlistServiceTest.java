package com.mediqueue.waitlist.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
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

import com.mediqueue.appointment.entity.Appointment;
import com.mediqueue.appointment.repository.AppointmentRepository;
import com.mediqueue.common.enums.AppointmentStatus;
import com.mediqueue.common.enums.UserRole;
import com.mediqueue.common.enums.WaitlistStatus;
import com.mediqueue.common.exception.BusinessException;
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

@ExtendWith(MockitoExtension.class)
class WaitlistServiceTest {

    @Mock
    private WaitlistRepository waitlistRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private WaitlistMapper mapper;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private WaitlistService waitlistService;

    private User testUser;
    private Patient testPatient;
    private Doctor testDoctor;
    private WaitlistEntry testEntry;
    private WaitlistEntryDto testEntryDto;
    private Appointment testAppointment;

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
                .lastName("Dupont")
                .build();

        testDoctor = Doctor.builder()
                .id(UUID.randomUUID())
                .firstName("Dr")
                .lastName("Martin")
                .build();

        testEntry = WaitlistEntry.builder()
                .id(UUID.randomUUID())
                .patient(testPatient)
                .doctor(testDoctor)
                .status(WaitlistStatus.WAITING)
                .urgencyLevel(1)
                .build();

        testEntryDto = WaitlistEntryDto.builder()
                .id(testEntry.getId())
                .patientId(testPatient.getId())
                .doctorId(testDoctor.getId())
                .status(WaitlistStatus.WAITING)
                .build();

        testAppointment = Appointment.builder()
                .id(UUID.randomUUID())
                .patient(testPatient)
                .doctor(testDoctor)
                .scheduledAt(LocalDateTime.now().plusDays(1))
                .status(AppointmentStatus.SCHEDULED)
                .build();
    }

    private void setupSecurityContext() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUser);
        SecurityContextHolder.setContext(securityContext);
    }

    @Nested
    @DisplayName("addToWaitlist")
    class AddToWaitlistTests {

        @Test
        @DisplayName("should add patient to waitlist successfully")
        void shouldAddPatientToWaitlistSuccessfully() {
            setupSecurityContext();

            CreateWaitlistRequest request = CreateWaitlistRequest.builder()
                    .doctorId(testDoctor.getId())
                    .urgencyLevel(1)
                    .build();

            when(patientRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testPatient));
            when(doctorRepository.findById(testDoctor.getId()))
                    .thenReturn(Optional.of(testDoctor));
            when(waitlistRepository.existsByPatientIdAndDoctorIdAndStatusIn(any(), any(), any()))
                    .thenReturn(false);
            when(mapper.toEntity(request)).thenReturn(testEntry);
            when(waitlistRepository.save(any(WaitlistEntry.class))).thenReturn(testEntry);
            when(mapper.toDto(testEntry)).thenReturn(testEntryDto);

            WaitlistEntryDto result = waitlistService.addToWaitlist(request);

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo(WaitlistStatus.WAITING);
            verify(waitlistRepository).save(any(WaitlistEntry.class));
        }

        @Test
        @DisplayName("should throw exception when patient not found")
        void shouldThrowExceptionWhenPatientNotFound() {
            setupSecurityContext();

            CreateWaitlistRequest request = CreateWaitlistRequest.builder()
                    .doctorId(testDoctor.getId())
                    .build();

            when(patientRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> waitlistService.addToWaitlist(request))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("should throw exception when doctor not found")
        void shouldThrowExceptionWhenDoctorNotFound() {
            setupSecurityContext();

            CreateWaitlistRequest request = CreateWaitlistRequest.builder()
                    .doctorId(UUID.randomUUID())
                    .build();

            when(patientRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testPatient));
            when(doctorRepository.findById(any())).thenReturn(Optional.empty());

            assertThatThrownBy(() -> waitlistService.addToWaitlist(request))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("should throw exception when already on waitlist")
        void shouldThrowExceptionWhenAlreadyOnWaitlist() {
            setupSecurityContext();

            CreateWaitlistRequest request = CreateWaitlistRequest.builder()
                    .doctorId(testDoctor.getId())
                    .build();

            when(patientRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testPatient));
            when(doctorRepository.findById(testDoctor.getId()))
                    .thenReturn(Optional.of(testDoctor));
            when(waitlistRepository.existsByPatientIdAndDoctorIdAndStatusIn(any(), any(), any()))
                    .thenReturn(true);

            assertThatThrownBy(() -> waitlistService.addToWaitlist(request))
                    .isInstanceOf(BusinessException.class);
        }
    }

    @Nested
    @DisplayName("getMyWaitlistEntries")
    class GetMyWaitlistEntriesTests {

        @Test
        @DisplayName("should return patient waitlist entries")
        void shouldReturnPatientWaitlistEntries() {
            setupSecurityContext();

            when(patientRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testPatient));
            when(waitlistRepository.findByPatientId(testPatient.getId()))
                    .thenReturn(List.of(testEntry));
            when(mapper.toDto(testEntry)).thenReturn(testEntryDto);

            List<WaitlistEntryDto> result = waitlistService.getMyWaitlistEntries();

            assertThat(result).hasSize(1);
        }
    }

    @Nested
    @DisplayName("getDoctorWaitlist")
    class GetDoctorWaitlistTests {

        @Test
        @DisplayName("should return doctor waitlist")
        void shouldReturnDoctorWaitlist() {
            when(waitlistRepository.findWaitingByDoctorId(testDoctor.getId()))
                    .thenReturn(List.of(testEntry));
            when(mapper.toDto(testEntry)).thenReturn(testEntryDto);

            List<WaitlistEntryDto> result = waitlistService.getDoctorWaitlist(testDoctor.getId());

            assertThat(result).hasSize(1);
        }
    }

    @Nested
    @DisplayName("notifyPatient")
    class NotifyPatientTests {

        @Test
        @DisplayName("should notify patient successfully")
        void shouldNotifyPatientSuccessfully() {
            when(waitlistRepository.findById(testEntry.getId()))
                    .thenReturn(Optional.of(testEntry));
            when(waitlistRepository.save(any(WaitlistEntry.class))).thenReturn(testEntry);
            when(mapper.toDto(testEntry)).thenReturn(testEntryDto);

            WaitlistEntryDto result = waitlistService.notifyPatient(
                    testEntry.getId(), testAppointment.getId());

            assertThat(result).isNotNull();
            verify(waitlistRepository).save(any(WaitlistEntry.class));
        }

        @Test
        @DisplayName("should throw exception when entry not found")
        void shouldThrowExceptionWhenEntryNotFound() {
            UUID unknownId = UUID.randomUUID();
            when(waitlistRepository.findById(unknownId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> waitlistService.notifyPatient(unknownId, testAppointment.getId()))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("should throw exception when entry not waiting")
        void shouldThrowExceptionWhenEntryNotWaiting() {
            testEntry.setStatus(WaitlistStatus.ASSIGNED);
            when(waitlistRepository.findById(testEntry.getId()))
                    .thenReturn(Optional.of(testEntry));

            assertThatThrownBy(() -> waitlistService.notifyPatient(
                    testEntry.getId(), testAppointment.getId()))
                    .isInstanceOf(BusinessException.class);
        }
    }

    @Nested
    @DisplayName("acceptSlot")
    class AcceptSlotTests {

        @Test
        @DisplayName("should accept slot successfully")
        void shouldAcceptSlotSuccessfully() {
            testEntry.setStatus(WaitlistStatus.NOTIFIED);
            testEntry.setResponseDeadline(LocalDateTime.now().plusMinutes(30));

            when(waitlistRepository.findById(testEntry.getId()))
                    .thenReturn(Optional.of(testEntry));
            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));
            when(waitlistRepository.save(any(WaitlistEntry.class))).thenReturn(testEntry);
            when(mapper.toDto(testEntry)).thenReturn(testEntryDto);

            WaitlistEntryDto result = waitlistService.acceptSlot(
                    testEntry.getId(), testAppointment.getId());

            assertThat(result).isNotNull();
            verify(waitlistRepository).save(any(WaitlistEntry.class));
        }

        @Test
        @DisplayName("should throw exception when not notified")
        void shouldThrowExceptionWhenNotNotified() {
            when(waitlistRepository.findById(testEntry.getId()))
                    .thenReturn(Optional.of(testEntry));

            assertThatThrownBy(() -> waitlistService.acceptSlot(
                    testEntry.getId(), testAppointment.getId()))
                    .isInstanceOf(BusinessException.class);
        }

        @Test
        @DisplayName("should throw exception when deadline expired")
        void shouldThrowExceptionWhenDeadlineExpired() {
            testEntry.setStatus(WaitlistStatus.NOTIFIED);
            testEntry.setResponseDeadline(LocalDateTime.now().minusMinutes(10));

            when(waitlistRepository.findById(testEntry.getId()))
                    .thenReturn(Optional.of(testEntry));
            when(waitlistRepository.save(any(WaitlistEntry.class))).thenReturn(testEntry);

            assertThatThrownBy(() -> waitlistService.acceptSlot(
                    testEntry.getId(), testAppointment.getId()))
                    .isInstanceOf(BusinessException.class);
        }
    }

    @Nested
    @DisplayName("cancelWaitlistEntry")
    class CancelWaitlistEntryTests {

        @Test
        @DisplayName("should cancel entry successfully")
        void shouldCancelEntrySuccessfully() {
            when(waitlistRepository.findById(testEntry.getId()))
                    .thenReturn(Optional.of(testEntry));

            waitlistService.cancelWaitlistEntry(testEntry.getId());

            verify(waitlistRepository).save(any(WaitlistEntry.class));
        }

        @Test
        @DisplayName("should throw exception when entry not found")
        void shouldThrowExceptionWhenEntryNotFound() {
            UUID unknownId = UUID.randomUUID();
            when(waitlistRepository.findById(unknownId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> waitlistService.cancelWaitlistEntry(unknownId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("should throw exception when entry not active")
        void shouldThrowExceptionWhenEntryNotActive() {
            testEntry.setStatus(WaitlistStatus.ASSIGNED);
            when(waitlistRepository.findById(testEntry.getId()))
                    .thenReturn(Optional.of(testEntry));

            assertThatThrownBy(() -> waitlistService.cancelWaitlistEntry(testEntry.getId()))
                    .isInstanceOf(BusinessException.class);
        }
    }

    @Nested
    @DisplayName("notifyNextInLine")
    class NotifyNextInLineTests {

        @Test
        @DisplayName("should notify next patient in line")
        void shouldNotifyNextPatientInLine() {
            when(waitlistRepository.findWaitingByDoctorId(testDoctor.getId()))
                    .thenReturn(List.of(testEntry));

            waitlistService.notifyNextInLine(testDoctor.getId());

            verify(waitlistRepository).save(any(WaitlistEntry.class));
        }

        @Test
        @DisplayName("should do nothing when no one is waiting")
        void shouldDoNothingWhenNoOneIsWaiting() {
            when(waitlistRepository.findWaitingByDoctorId(testDoctor.getId()))
                    .thenReturn(List.of());

            waitlistService.notifyNextInLine(testDoctor.getId());
        }
    }

    @Nested
    @DisplayName("processExpiredNotifications")
    class ProcessExpiredNotificationsTests {

        @Test
        @DisplayName("should process expired notifications")
        void shouldProcessExpiredNotifications() {
            testEntry.setStatus(WaitlistStatus.NOTIFIED);
            testEntry.setResponseDeadline(LocalDateTime.now().minusMinutes(10));

            when(waitlistRepository.findExpiredNotifications(any(LocalDateTime.class)))
                    .thenReturn(List.of(testEntry));
            when(waitlistRepository.findWaitingByDoctorId(testDoctor.getId()))
                    .thenReturn(List.of());

            waitlistService.processExpiredNotifications();

            verify(waitlistRepository).save(testEntry);
        }
    }

    @Nested
    @DisplayName("onAppointmentCancelled")
    class OnAppointmentCancelledTests {

        @Test
        @DisplayName("should notify next in line when appointment cancelled")
        void shouldNotifyNextInLineWhenAppointmentCancelled() {
            testAppointment.setStatus(AppointmentStatus.CANCELLED);
            when(waitlistRepository.findWaitingByDoctorId(testDoctor.getId()))
                    .thenReturn(List.of(testEntry));

            waitlistService.onAppointmentCancelled(testAppointment);

            verify(waitlistRepository).save(any(WaitlistEntry.class));
        }

        @Test
        @DisplayName("should not notify when appointment not cancelled")
        void shouldNotNotifyWhenAppointmentNotCancelled() {
            testAppointment.setStatus(AppointmentStatus.COMPLETED);

            waitlistService.onAppointmentCancelled(testAppointment);
        }
    }

    @Nested
    @DisplayName("countWaiting")
    class CountWaitingTests {

        @Test
        @DisplayName("should return count of waiting entries")
        void shouldReturnCountOfWaitingEntries() {
            when(waitlistRepository.countWaitingByDoctorId(testDoctor.getId()))
                    .thenReturn(5L);

            long result = waitlistService.countWaiting(testDoctor.getId());

            assertThat(result).isEqualTo(5L);
        }
    }

}
