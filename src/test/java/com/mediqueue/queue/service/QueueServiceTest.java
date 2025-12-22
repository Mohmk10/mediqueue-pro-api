package com.mediqueue.queue.service;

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

import com.mediqueue.appointment.entity.Appointment;
import com.mediqueue.appointment.repository.AppointmentRepository;
import com.mediqueue.common.enums.AppointmentStatus;
import com.mediqueue.common.enums.QueueStatus;
import com.mediqueue.common.exception.BusinessException;
import com.mediqueue.common.exception.ResourceNotFoundException;
import com.mediqueue.queue.dto.QueueEntryDto;
import com.mediqueue.queue.dto.QueueStateDto;
import com.mediqueue.queue.entity.QueueEntry;
import com.mediqueue.queue.mapper.QueueMapper;
import com.mediqueue.queue.repository.QueueEntryRepository;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.entity.Patient;
import com.mediqueue.user.repository.DoctorRepository;

@ExtendWith(MockitoExtension.class)
class QueueServiceTest {

    @Mock
    private QueueEntryRepository queueEntryRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private QueueMapper queueMapper;

    @Mock
    private QueueWebSocketService webSocketService;

    @InjectMocks
    private QueueService queueService;

    private Patient testPatient;
    private Doctor testDoctor;
    private Appointment testAppointment;
    private QueueEntry testQueueEntry;

    @BeforeEach
    void setUp() {
        testPatient = Patient.builder()
                .id(UUID.randomUUID())
                .firstName("Jean")
                .lastName("Patient")
                .build();

        testDoctor = Doctor.builder()
                .id(UUID.randomUUID())
                .firstName("Dr")
                .lastName("Médecin")
                .consultationDurationMinutes(30)
                .build();

        testAppointment = Appointment.builder()
                .id(UUID.randomUUID())
                .patient(testPatient)
                .doctor(testDoctor)
                .scheduledAt(LocalDateTime.now())
                .status(AppointmentStatus.CONFIRMED)
                .build();

        testQueueEntry = QueueEntry.builder()
                .id(UUID.randomUUID())
                .appointment(testAppointment)
                .doctor(testDoctor)
                .position(1)
                .status(QueueStatus.WAITING)
                .checkedInAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("checkIn")
    class CheckInTests {

        @Test
        @DisplayName("should check in patient successfully")
        void shouldCheckInSuccessfully() {
            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));
            when(queueEntryRepository.existsByAppointmentId(testAppointment.getId()))
                    .thenReturn(false);
            when(queueEntryRepository.findMaxPositionByDoctorIdToday(testDoctor.getId()))
                    .thenReturn(Optional.of(0));
            when(queueEntryRepository.countWaitingByDoctorId(testDoctor.getId()))
                    .thenReturn(0);
            when(queueEntryRepository.save(any(QueueEntry.class)))
                    .thenReturn(testQueueEntry);
            when(queueMapper.toDto(any(QueueEntry.class)))
                    .thenReturn(QueueEntryDto.builder()
                            .id(testQueueEntry.getId())
                            .position(1)
                            .status(QueueStatus.WAITING)
                            .build());
            when(queueEntryRepository.findActiveByDoctorId(testDoctor.getId()))
                    .thenReturn(List.of(testQueueEntry));
            when(doctorRepository.findById(testDoctor.getId()))
                    .thenReturn(Optional.of(testDoctor));

            QueueEntryDto result = queueService.checkIn(testAppointment.getId());

            assertThat(result).isNotNull();
            assertThat(result.getPosition()).isEqualTo(1);
            assertThat(result.getStatus()).isEqualTo(QueueStatus.WAITING);
            verify(queueEntryRepository).save(any(QueueEntry.class));
        }

        @Test
        @DisplayName("should throw exception when appointment not found")
        void shouldThrowExceptionWhenAppointmentNotFound() {
            when(appointmentRepository.findById(any()))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> queueService.checkIn(UUID.randomUUID()))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("should throw exception when already in queue")
        void shouldThrowExceptionWhenAlreadyInQueue() {
            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));
            when(queueEntryRepository.existsByAppointmentId(testAppointment.getId()))
                    .thenReturn(true);

            assertThatThrownBy(() -> queueService.checkIn(testAppointment.getId()))
                    .isInstanceOf(BusinessException.class);
        }
    }

    @Nested
    @DisplayName("callNextPatient")
    class CallNextPatientTests {

        @Test
        @DisplayName("should call next patient successfully")
        void shouldCallNextPatientSuccessfully() {
            when(queueEntryRepository.findCurrentCalled(testDoctor.getId()))
                    .thenReturn(Optional.empty());
            when(queueEntryRepository.findNextWaiting(testDoctor.getId()))
                    .thenReturn(Optional.of(testQueueEntry));
            when(queueEntryRepository.save(any(QueueEntry.class)))
                    .thenReturn(testQueueEntry);
            when(queueMapper.toDto(any(QueueEntry.class)))
                    .thenReturn(QueueEntryDto.builder()
                            .id(testQueueEntry.getId())
                            .doctorId(testDoctor.getId())
                            .status(QueueStatus.CALLED)
                            .patient(QueueEntryDto.PatientInfo.builder()
                                    .id(testPatient.getId())
                                    .fullName("Jean Patient")
                                    .build())
                            .build());
            when(queueEntryRepository.findActiveByDoctorId(testDoctor.getId()))
                    .thenReturn(List.of());
            when(doctorRepository.findById(testDoctor.getId()))
                    .thenReturn(Optional.of(testDoctor));

            QueueEntryDto result = queueService.callNextPatient(testDoctor.getId());

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo(QueueStatus.CALLED);
        }

        @Test
        @DisplayName("should throw exception when no patient waiting")
        void shouldThrowExceptionWhenNoPatientWaiting() {
            when(queueEntryRepository.findCurrentCalled(testDoctor.getId()))
                    .thenReturn(Optional.empty());
            when(queueEntryRepository.findNextWaiting(testDoctor.getId()))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> queueService.callNextPatient(testDoctor.getId()))
                    .isInstanceOf(BusinessException.class);
        }
    }

    @Nested
    @DisplayName("getQueueState")
    class GetQueueStateTests {

        @Test
        @DisplayName("should return queue state")
        void shouldReturnQueueState() {
            when(doctorRepository.findById(testDoctor.getId()))
                    .thenReturn(Optional.of(testDoctor));
            when(queueEntryRepository.findActiveByDoctorId(testDoctor.getId()))
                    .thenReturn(List.of(testQueueEntry));
            when(queueMapper.toDto(testQueueEntry))
                    .thenReturn(QueueEntryDto.builder()
                            .id(testQueueEntry.getId())
                            .position(1)
                            .status(QueueStatus.WAITING)
                            .build());

            QueueStateDto result = queueService.getQueueState(testDoctor.getId());

            assertThat(result).isNotNull();
            assertThat(result.getDoctorId()).isEqualTo(testDoctor.getId());
            assertThat(result.getTotalWaiting()).isEqualTo(1);
        }
    }

}
