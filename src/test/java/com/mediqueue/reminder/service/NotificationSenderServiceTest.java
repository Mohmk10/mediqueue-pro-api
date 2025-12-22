package com.mediqueue.reminder.service;

import static org.assertj.core.api.Assertions.assertThatNoException;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mediqueue.appointment.entity.Appointment;
import com.mediqueue.common.enums.AppointmentStatus;
import com.mediqueue.common.enums.ReminderChannel;
import com.mediqueue.common.enums.ReminderStatus;
import com.mediqueue.common.enums.ReminderType;
import com.mediqueue.common.enums.UserRole;
import com.mediqueue.reminder.entity.Reminder;
import com.mediqueue.security.entity.User;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.entity.Patient;

@ExtendWith(MockitoExtension.class)
class NotificationSenderServiceTest {

    @InjectMocks
    private NotificationSenderService notificationSenderService;

    private Reminder testReminder;
    private Appointment testAppointment;
    private Patient testPatient;
    private Doctor testDoctor;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("patient@test.com")
                .phone("+221771234567")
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
                .speciality("Généraliste")
                .build();

        testAppointment = Appointment.builder()
                .id(UUID.randomUUID())
                .patient(testPatient)
                .doctor(testDoctor)
                .scheduledAt(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0))
                .durationMinutes(30)
                .status(AppointmentStatus.SCHEDULED)
                .build();

        testReminder = Reminder.builder()
                .id(UUID.randomUUID())
                .appointment(testAppointment)
                .type(ReminderType.CONFIRMATION)
                .channel(ReminderChannel.EMAIL)
                .status(ReminderStatus.PENDING)
                .scheduledAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("send via EMAIL")
    class SendEmailTests {

        @Test
        @DisplayName("should send confirmation email")
        void shouldSendConfirmationEmail() {
            testReminder.setChannel(ReminderChannel.EMAIL);
            testReminder.setType(ReminderType.CONFIRMATION);

            assertThatNoException().isThrownBy(() -> 
                notificationSenderService.send(testReminder)
            );
        }

        @Test
        @DisplayName("should send 48h reminder email")
        void shouldSend48hReminderEmail() {
            testReminder.setChannel(ReminderChannel.EMAIL);
            testReminder.setType(ReminderType.REMINDER_48H);

            assertThatNoException().isThrownBy(() -> 
                notificationSenderService.send(testReminder)
            );
        }

        @Test
        @DisplayName("should send 24h reminder email")
        void shouldSend24hReminderEmail() {
            testReminder.setChannel(ReminderChannel.EMAIL);
            testReminder.setType(ReminderType.REMINDER_24H);

            assertThatNoException().isThrownBy(() -> 
                notificationSenderService.send(testReminder)
            );
        }

        @Test
        @DisplayName("should send 2h reminder email")
        void shouldSend2hReminderEmail() {
            testReminder.setChannel(ReminderChannel.EMAIL);
            testReminder.setType(ReminderType.REMINDER_2H);

            assertThatNoException().isThrownBy(() -> 
                notificationSenderService.send(testReminder)
            );
        }

        @Test
        @DisplayName("should send queue turn email")
        void shouldSendQueueTurnEmail() {
            testReminder.setChannel(ReminderChannel.EMAIL);
            testReminder.setType(ReminderType.QUEUE_TURN);

            assertThatNoException().isThrownBy(() -> 
                notificationSenderService.send(testReminder)
            );
        }
    }

    @Nested
    @DisplayName("send via SMS")
    class SendSmsTests {

        @Test
        @DisplayName("should send confirmation SMS")
        void shouldSendConfirmationSms() {
            testReminder.setChannel(ReminderChannel.SMS);
            testReminder.setType(ReminderType.CONFIRMATION);

            assertThatNoException().isThrownBy(() -> 
                notificationSenderService.send(testReminder)
            );
        }

        @Test
        @DisplayName("should send 48h reminder SMS")
        void shouldSend48hReminderSms() {
            testReminder.setChannel(ReminderChannel.SMS);
            testReminder.setType(ReminderType.REMINDER_48H);

            assertThatNoException().isThrownBy(() -> 
                notificationSenderService.send(testReminder)
            );
        }

        @Test
        @DisplayName("should send 24h reminder SMS")
        void shouldSend24hReminderSms() {
            testReminder.setChannel(ReminderChannel.SMS);
            testReminder.setType(ReminderType.REMINDER_24H);

            assertThatNoException().isThrownBy(() -> 
                notificationSenderService.send(testReminder)
            );
        }

        @Test
        @DisplayName("should send 2h reminder SMS")
        void shouldSend2hReminderSms() {
            testReminder.setChannel(ReminderChannel.SMS);
            testReminder.setType(ReminderType.REMINDER_2H);

            assertThatNoException().isThrownBy(() -> 
                notificationSenderService.send(testReminder)
            );
        }

        @Test
        @DisplayName("should send queue turn SMS")
        void shouldSendQueueTurnSms() {
            testReminder.setChannel(ReminderChannel.SMS);
            testReminder.setType(ReminderType.QUEUE_TURN);

            assertThatNoException().isThrownBy(() -> 
                notificationSenderService.send(testReminder)
            );
        }
    }

    @Nested
    @DisplayName("send via PUSH")
    class SendPushTests {

        @Test
        @DisplayName("should send confirmation push")
        void shouldSendConfirmationPush() {
            testReminder.setChannel(ReminderChannel.PUSH);
            testReminder.setType(ReminderType.CONFIRMATION);

            assertThatNoException().isThrownBy(() -> 
                notificationSenderService.send(testReminder)
            );
        }

        @Test
        @DisplayName("should send 48h reminder push")
        void shouldSend48hReminderPush() {
            testReminder.setChannel(ReminderChannel.PUSH);
            testReminder.setType(ReminderType.REMINDER_48H);

            assertThatNoException().isThrownBy(() -> 
                notificationSenderService.send(testReminder)
            );
        }

        @Test
        @DisplayName("should send queue turn push")
        void shouldSendQueueTurnPush() {
            testReminder.setChannel(ReminderChannel.PUSH);
            testReminder.setType(ReminderType.QUEUE_TURN);

            assertThatNoException().isThrownBy(() -> 
                notificationSenderService.send(testReminder)
            );
        }
    }

    @Nested
    @DisplayName("send via WHATSAPP")
    class SendWhatsAppTests {

        @Test
        @DisplayName("should send confirmation WhatsApp")
        void shouldSendConfirmationWhatsApp() {
            testReminder.setChannel(ReminderChannel.WHATSAPP);
            testReminder.setType(ReminderType.CONFIRMATION);

            assertThatNoException().isThrownBy(() -> 
                notificationSenderService.send(testReminder)
            );
        }

        @Test
        @DisplayName("should send 24h reminder WhatsApp")
        void shouldSend24hReminderWhatsApp() {
            testReminder.setChannel(ReminderChannel.WHATSAPP);
            testReminder.setType(ReminderType.REMINDER_24H);

            assertThatNoException().isThrownBy(() -> 
                notificationSenderService.send(testReminder)
            );
        }
    }

}
