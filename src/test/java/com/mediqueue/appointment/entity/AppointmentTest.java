package com.mediqueue.appointment.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.mediqueue.common.enums.AppointmentStatus;
import com.mediqueue.common.enums.AppointmentType;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.entity.Patient;

class AppointmentTest {

    private Appointment appointment;
    private Patient testPatient;
    private Doctor testDoctor;

    @BeforeEach
    void setUp() {
        testPatient = Patient.builder()
                .id(UUID.randomUUID())
                .firstName("Jean")
                .lastName("Dupont")
                .build();

        testDoctor = Doctor.builder()
                .id(UUID.randomUUID())
                .firstName("Dr")
                .lastName("Martin")
                .speciality("Généraliste")
                .build();

        appointment = Appointment.builder()
                .id(UUID.randomUUID())
                .patient(testPatient)
                .doctor(testDoctor)
                .scheduledAt(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0))
                .durationMinutes(30)
                .status(AppointmentStatus.SCHEDULED)
                .type(AppointmentType.FIRST_VISIT)
                .reason("Consultation générale")
                .build();
    }

    @Nested
    @DisplayName("getEndTime")
    class GetEndTimeTests {

        @Test
        @DisplayName("should return scheduled time plus duration")
        void shouldReturnScheduledTimePlusDuration() {
            LocalDateTime scheduledAt = LocalDateTime.of(2025, 1, 15, 10, 0);
            appointment.setScheduledAt(scheduledAt);
            appointment.setDurationMinutes(30);

            LocalDateTime endTime = appointment.getEndTime();

            assertThat(endTime).isEqualTo(LocalDateTime.of(2025, 1, 15, 10, 30));
        }

        @Test
        @DisplayName("should handle 60 minute duration")
        void shouldHandle60MinuteDuration() {
            LocalDateTime scheduledAt = LocalDateTime.of(2025, 1, 15, 10, 0);
            appointment.setScheduledAt(scheduledAt);
            appointment.setDurationMinutes(60);

            LocalDateTime endTime = appointment.getEndTime();

            assertThat(endTime).isEqualTo(LocalDateTime.of(2025, 1, 15, 11, 0));
        }

        @Test
        @DisplayName("should handle appointment crossing midnight")
        void shouldHandleAppointmentCrossingMidnight() {
            LocalDateTime scheduledAt = LocalDateTime.of(2025, 1, 15, 23, 45);
            appointment.setScheduledAt(scheduledAt);
            appointment.setDurationMinutes(30);

            LocalDateTime endTime = appointment.getEndTime();

            assertThat(endTime).isEqualTo(LocalDateTime.of(2025, 1, 16, 0, 15));
        }
    }

    @Nested
    @DisplayName("isCancellable")
    class IsCancellableTests {

        @Test
        @DisplayName("should return true when SCHEDULED")
        void shouldReturnTrueWhenScheduled() {
            appointment.setStatus(AppointmentStatus.SCHEDULED);

            assertThat(appointment.isCancellable()).isTrue();
        }

        @Test
        @DisplayName("should return true when CONFIRMED")
        void shouldReturnTrueWhenConfirmed() {
            appointment.setStatus(AppointmentStatus.CONFIRMED);

            assertThat(appointment.isCancellable()).isTrue();
        }

        @Test
        @DisplayName("should return false when CHECKED_IN")
        void shouldReturnFalseWhenCheckedIn() {
            appointment.setStatus(AppointmentStatus.CHECKED_IN);

            assertThat(appointment.isCancellable()).isFalse();
        }

        @Test
        @DisplayName("should return false when IN_PROGRESS")
        void shouldReturnFalseWhenInProgress() {
            appointment.setStatus(AppointmentStatus.IN_PROGRESS);

            assertThat(appointment.isCancellable()).isFalse();
        }

        @Test
        @DisplayName("should return false when COMPLETED")
        void shouldReturnFalseWhenCompleted() {
            appointment.setStatus(AppointmentStatus.COMPLETED);

            assertThat(appointment.isCancellable()).isFalse();
        }

        @Test
        @DisplayName("should return false when already CANCELLED")
        void shouldReturnFalseWhenCancelled() {
            appointment.setStatus(AppointmentStatus.CANCELLED);

            assertThat(appointment.isCancellable()).isFalse();
        }

        @Test
        @DisplayName("should return false when NO_SHOW")
        void shouldReturnFalseWhenNoShow() {
            appointment.setStatus(AppointmentStatus.NO_SHOW);

            assertThat(appointment.isCancellable()).isFalse();
        }
    }

    @Nested
    @DisplayName("isModifiable")
    class IsModifiableTests {

        @Test
        @DisplayName("should return true when SCHEDULED")
        void shouldReturnTrueWhenScheduled() {
            appointment.setStatus(AppointmentStatus.SCHEDULED);

            assertThat(appointment.isModifiable()).isTrue();
        }

        @Test
        @DisplayName("should return true when CONFIRMED")
        void shouldReturnTrueWhenConfirmed() {
            appointment.setStatus(AppointmentStatus.CONFIRMED);

            assertThat(appointment.isModifiable()).isTrue();
        }

        @Test
        @DisplayName("should return false when CHECKED_IN")
        void shouldReturnFalseWhenCheckedIn() {
            appointment.setStatus(AppointmentStatus.CHECKED_IN);

            assertThat(appointment.isModifiable()).isFalse();
        }

        @Test
        @DisplayName("should return false when IN_PROGRESS")
        void shouldReturnFalseWhenInProgress() {
            appointment.setStatus(AppointmentStatus.IN_PROGRESS);

            assertThat(appointment.isModifiable()).isFalse();
        }

        @Test
        @DisplayName("should return false when COMPLETED")
        void shouldReturnFalseWhenCompleted() {
            appointment.setStatus(AppointmentStatus.COMPLETED);

            assertThat(appointment.isModifiable()).isFalse();
        }
    }

    @Nested
    @DisplayName("isPast")
    class IsPastTests {

        @Test
        @DisplayName("should return true when scheduled in the past")
        void shouldReturnTrueWhenPast() {
            appointment.setScheduledAt(LocalDateTime.now().minusDays(1));

            assertThat(appointment.isPast()).isTrue();
        }

        @Test
        @DisplayName("should return false when scheduled in the future")
        void shouldReturnFalseWhenFuture() {
            appointment.setScheduledAt(LocalDateTime.now().plusDays(1));

            assertThat(appointment.isPast()).isFalse();
        }

        @Test
        @DisplayName("should return true when scheduled just passed")
        void shouldReturnTrueWhenJustPassed() {
            appointment.setScheduledAt(LocalDateTime.now().minusMinutes(1));

            assertThat(appointment.isPast()).isTrue();
        }
    }

    @Nested
    @DisplayName("lifecycle callbacks")
    class LifecycleCallbackTests {

        @Test
        @DisplayName("should set timestamps on create")
        void shouldSetTimestampsOnCreate() {
            Appointment newAppointment = Appointment.builder()
                    .patient(testPatient)
                    .doctor(testDoctor)
                    .scheduledAt(LocalDateTime.now().plusDays(1))
                    .build();

            newAppointment.onCreate();

            assertThat(newAppointment.getCreatedAt()).isNotNull();
            assertThat(newAppointment.getUpdatedAt()).isNotNull();
        }

        @Test
        @DisplayName("should update timestamp on update")
        void shouldUpdateTimestampOnUpdate() {
            appointment.onCreate();
            LocalDateTime originalUpdatedAt = appointment.getUpdatedAt();

            appointment.onUpdate();

            assertThat(appointment.getUpdatedAt()).isNotNull();
            assertThat(appointment.getUpdatedAt()).isAfterOrEqualTo(originalUpdatedAt);
        }
    }

    @Nested
    @DisplayName("builder defaults")
    class BuilderDefaultsTests {

        @Test
        @DisplayName("should set default duration to 30 minutes")
        void shouldSetDefaultDuration() {
            Appointment newAppointment = Appointment.builder()
                    .patient(testPatient)
                    .doctor(testDoctor)
                    .scheduledAt(LocalDateTime.now())
                    .build();

            assertThat(newAppointment.getDurationMinutes()).isEqualTo(30);
        }

        @Test
        @DisplayName("should set default status to SCHEDULED")
        void shouldSetDefaultStatus() {
            Appointment newAppointment = Appointment.builder()
                    .patient(testPatient)
                    .doctor(testDoctor)
                    .scheduledAt(LocalDateTime.now())
                    .build();

            assertThat(newAppointment.getStatus()).isEqualTo(AppointmentStatus.SCHEDULED);
        }

        @Test
        @DisplayName("should set default type to FIRST_VISIT")
        void shouldSetDefaultType() {
            Appointment newAppointment = Appointment.builder()
                    .patient(testPatient)
                    .doctor(testDoctor)
                    .scheduledAt(LocalDateTime.now())
                    .build();

            assertThat(newAppointment.getType()).isEqualTo(AppointmentType.FIRST_VISIT);
        }
    }

}
