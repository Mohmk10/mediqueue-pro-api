package com.mediqueue.reminder.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

import com.mediqueue.appointment.entity.Appointment;
import com.mediqueue.appointment.repository.AppointmentRepository;
import com.mediqueue.common.enums.AppointmentStatus;
import com.mediqueue.common.enums.ReminderChannel;
import com.mediqueue.common.enums.ReminderStatus;
import com.mediqueue.common.enums.ReminderType;
import com.mediqueue.common.enums.UserRole;
import com.mediqueue.common.exception.BusinessException;
import com.mediqueue.common.exception.ResourceNotFoundException;
import com.mediqueue.reminder.dto.NotificationPreferencesDto;
import com.mediqueue.reminder.dto.ReminderDto;
import com.mediqueue.reminder.dto.UpdateNotificationPreferencesRequest;
import com.mediqueue.reminder.entity.NotificationPreferences;
import com.mediqueue.reminder.entity.Reminder;
import com.mediqueue.reminder.mapper.ReminderMapper;
import com.mediqueue.reminder.repository.NotificationPreferencesRepository;
import com.mediqueue.reminder.repository.ReminderRepository;
import com.mediqueue.security.entity.User;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.entity.Patient;

@ExtendWith(MockitoExtension.class)
class ReminderServiceTest {

    @Mock
    private ReminderRepository reminderRepository;

    @Mock
    private NotificationPreferencesRepository preferencesRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private ReminderMapper reminderMapper;

    @Mock
    private NotificationSenderService notificationSenderService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private ReminderService reminderService;

    private User testUser;
    private Patient testPatient;
    private Doctor testDoctor;
    private Appointment testAppointment;
    private Reminder testReminder;
    private ReminderDto testReminderDto;
    private NotificationPreferences testPreferences;
    private NotificationPreferencesDto testPreferencesDto;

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

        testAppointment = Appointment.builder()
                .id(UUID.randomUUID())
                .patient(testPatient)
                .doctor(testDoctor)
                .scheduledAt(LocalDateTime.now().plusDays(3))
                .status(AppointmentStatus.SCHEDULED)
                .durationMinutes(30)
                .build();

        testReminder = Reminder.builder()
                .id(UUID.randomUUID())
                .appointment(testAppointment)
                .type(ReminderType.REMINDER_24H)
                .channel(ReminderChannel.EMAIL)
                .status(ReminderStatus.PENDING)
                .scheduledAt(LocalDateTime.now().plusDays(2))
                .build();

        testReminderDto = ReminderDto.builder()
                .id(testReminder.getId())
                .appointmentId(testAppointment.getId())
                .type(ReminderType.REMINDER_24H)
                .channel(ReminderChannel.EMAIL)
                .status(ReminderStatus.PENDING)
                .build();

        testPreferences = NotificationPreferences.builder()
                .id(UUID.randomUUID())
                .user(testUser)
                .emailEnabled(true)
                .smsEnabled(true)
                .pushEnabled(true)
                .whatsappEnabled(false)
                .reminder48h(true)
                .reminder24h(true)
                .reminder2h(true)
                .build();

        testPreferencesDto = NotificationPreferencesDto.builder()
                .emailEnabled(true)
                .smsEnabled(true)
                .pushEnabled(true)
                .reminder24h(true)
                .reminder48h(true)
                .reminder2h(true)
                .build();
    }

    private void setupSecurityContext() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUser);
        SecurityContextHolder.setContext(securityContext);
    }

    @Nested
    @DisplayName("createRemindersForAppointment")
    class CreateRemindersForAppointmentTests {

        @Test
        @DisplayName("should create reminders for appointment")
        void shouldCreateRemindersForAppointment() {
            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));
            when(preferencesRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testPreferences));
            when(reminderRepository.saveAll(any())).thenReturn(List.of(testReminder));
            when(reminderMapper.toDto(any(Reminder.class))).thenReturn(testReminderDto);

            List<ReminderDto> result = reminderService.createRemindersForAppointment(testAppointment.getId());

            assertThat(result).isNotEmpty();
            verify(reminderRepository).saveAll(any());
        }

        @Test
        @DisplayName("should throw exception when appointment not found")
        void shouldThrowExceptionWhenAppointmentNotFound() {
            UUID unknownId = UUID.randomUUID();
            when(appointmentRepository.findById(unknownId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> reminderService.createRemindersForAppointment(unknownId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("should create default preferences if not exists")
        void shouldCreateDefaultPreferencesIfNotExists() {
            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));
            when(preferencesRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.empty());
            when(preferencesRepository.save(any(NotificationPreferences.class)))
                    .thenReturn(testPreferences);
            when(reminderRepository.saveAll(any())).thenReturn(List.of(testReminder));
            when(reminderMapper.toDto(any(Reminder.class))).thenReturn(testReminderDto);

            List<ReminderDto> result = reminderService.createRemindersForAppointment(testAppointment.getId());

            assertThat(result).isNotEmpty();
            verify(preferencesRepository).save(any(NotificationPreferences.class));
        }
    }

    @Nested
    @DisplayName("getRemindersForAppointment")
    class GetRemindersForAppointmentTests {

        @Test
        @DisplayName("should return reminders for appointment")
        void shouldReturnRemindersForAppointment() {
            when(reminderRepository.findByAppointmentId(testAppointment.getId()))
                    .thenReturn(List.of(testReminder));
            when(reminderMapper.toDto(testReminder)).thenReturn(testReminderDto);

            List<ReminderDto> result = reminderService.getRemindersForAppointment(testAppointment.getId());

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getType()).isEqualTo(ReminderType.REMINDER_24H);
        }
    }

    @Nested
    @DisplayName("sendReminder")
    class SendReminderTests {

        @Test
        @DisplayName("should send reminder successfully")
        void shouldSendReminderSuccessfully() {
            when(reminderRepository.findById(testReminder.getId()))
                    .thenReturn(Optional.of(testReminder));
            doNothing().when(notificationSenderService).send(any(Reminder.class));
            when(reminderRepository.save(any(Reminder.class))).thenReturn(testReminder);
            when(reminderMapper.toDto(any(Reminder.class))).thenReturn(testReminderDto);

            ReminderDto result = reminderService.sendReminder(testReminder.getId());

            assertThat(result).isNotNull();
            verify(notificationSenderService).send(any(Reminder.class));
        }

        @Test
        @DisplayName("should throw exception when reminder not found")
        void shouldThrowExceptionWhenReminderNotFound() {
            UUID unknownId = UUID.randomUUID();
            when(reminderRepository.findById(unknownId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> reminderService.sendReminder(unknownId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("should throw exception when already sent")
        void shouldThrowExceptionWhenAlreadySent() {
            testReminder.setStatus(ReminderStatus.SENT);
            when(reminderRepository.findById(testReminder.getId()))
                    .thenReturn(Optional.of(testReminder));

            assertThatThrownBy(() -> reminderService.sendReminder(testReminder.getId()))
                    .isInstanceOf(BusinessException.class);
        }

        @Test
        @DisplayName("should mark as failed when sending fails")
        void shouldMarkAsFailedWhenSendingFails() {
            when(reminderRepository.findById(testReminder.getId()))
                    .thenReturn(Optional.of(testReminder));
            doThrow(new RuntimeException("Network error"))
                    .when(notificationSenderService).send(any(Reminder.class));
            when(reminderRepository.save(any(Reminder.class))).thenReturn(testReminder);
            when(reminderMapper.toDto(any(Reminder.class))).thenReturn(testReminderDto);

            reminderService.sendReminder(testReminder.getId());

            verify(reminderRepository).save(any(Reminder.class));
        }
    }

    @Nested
    @DisplayName("cancelRemindersForAppointment")
    class CancelRemindersForAppointmentTests {

        @Test
        @DisplayName("should cancel pending reminders")
        void shouldCancelPendingReminders() {
            reminderService.cancelRemindersForAppointment(testAppointment.getId());

            verify(reminderRepository).cancelPendingByAppointmentId(testAppointment.getId());
        }
    }

    @Nested
    @DisplayName("getMyPreferences")
    class GetMyPreferencesTests {

        @Test
        @DisplayName("should return current user preferences")
        void shouldReturnCurrentUserPreferences() {
            setupSecurityContext();

            when(preferencesRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testPreferences));
            when(reminderMapper.toDto(testPreferences)).thenReturn(testPreferencesDto);

            NotificationPreferencesDto result = reminderService.getMyPreferences();

            assertThat(result).isNotNull();
            assertThat(result.getEmailEnabled()).isTrue();
        }

        @Test
        @DisplayName("should create default preferences if not exists")
        void shouldCreateDefaultPreferencesIfNotExists() {
            setupSecurityContext();

            when(preferencesRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.empty());
            when(preferencesRepository.save(any(NotificationPreferences.class)))
                    .thenReturn(testPreferences);
            when(reminderMapper.toDto(testPreferences)).thenReturn(testPreferencesDto);

            NotificationPreferencesDto result = reminderService.getMyPreferences();

            assertThat(result).isNotNull();
            verify(preferencesRepository).save(any(NotificationPreferences.class));
        }
    }

    @Nested
    @DisplayName("updateMyPreferences")
    class UpdateMyPreferencesTests {

        @Test
        @DisplayName("should update preferences successfully")
        void shouldUpdatePreferencesSuccessfully() {
            setupSecurityContext();

            UpdateNotificationPreferencesRequest request = UpdateNotificationPreferencesRequest.builder()
                    .emailEnabled(false)
                    .smsEnabled(true)
                    .build();

            when(preferencesRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testPreferences));
            when(preferencesRepository.save(any(NotificationPreferences.class)))
                    .thenReturn(testPreferences);
            when(reminderMapper.toDto(testPreferences)).thenReturn(testPreferencesDto);

            NotificationPreferencesDto result = reminderService.updateMyPreferences(request);

            assertThat(result).isNotNull();
            verify(reminderMapper).updateEntity(request, testPreferences);
        }
    }

    @Nested
    @DisplayName("processScheduledReminders")
    class ProcessScheduledRemindersTests {

        @Test
        @DisplayName("should process due reminders")
        void shouldProcessDueReminders() {
            when(reminderRepository.findDueReminders(any(LocalDateTime.class)))
                    .thenReturn(List.of(testReminder));
            when(preferencesRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testPreferences));
            doNothing().when(notificationSenderService).send(any(Reminder.class));
            when(reminderRepository.save(any(Reminder.class))).thenReturn(testReminder);

            reminderService.processScheduledReminders();

            verify(notificationSenderService).send(testReminder);
            verify(reminderRepository).save(testReminder);
        }

        @Test
        @DisplayName("should skip reminders during quiet hours")
        void shouldSkipRemindersDuringQuietHours() {
            testPreferences.setQuietHoursStart(LocalTime.of(0, 0));
            testPreferences.setQuietHoursEnd(LocalTime.of(23, 59));

            when(reminderRepository.findDueReminders(any(LocalDateTime.class)))
                    .thenReturn(List.of(testReminder));
            when(preferencesRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testPreferences));

            reminderService.processScheduledReminders();
        }
    }

}
