package com.mediqueue.waitlist.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.mediqueue.appointment.entity.Appointment;
import com.mediqueue.common.enums.WaitlistStatus;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.entity.Patient;

class WaitlistEntryTest {

    private WaitlistEntry waitlistEntry;
    private Patient testPatient;
    private Doctor testDoctor;
    private Appointment testAppointment;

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

        testAppointment = Appointment.builder()
                .id(UUID.randomUUID())
                .patient(testPatient)
                .doctor(testDoctor)
                .scheduledAt(LocalDateTime.now().plusDays(1))
                .build();

        waitlistEntry = WaitlistEntry.builder()
                .id(UUID.randomUUID())
                .patient(testPatient)
                .doctor(testDoctor)
                .urgencyLevel(2)
                .status(WaitlistStatus.WAITING)
                .notes("Urgent consultation")
                .build();
    }

    @Nested
    @DisplayName("notify")
    class NotifyTests {

        @Test
        @DisplayName("should set status to notified and set deadline")
        void shouldSetStatusToNotifiedAndSetDeadline() {
            LocalDateTime deadline = LocalDateTime.now().plusMinutes(30);

            waitlistEntry.notify(deadline);

            assertThat(waitlistEntry.getStatus()).isEqualTo(WaitlistStatus.NOTIFIED);
            assertThat(waitlistEntry.getNotifiedAt()).isNotNull();
            assertThat(waitlistEntry.getResponseDeadline()).isEqualTo(deadline);
        }
    }

    @Nested
    @DisplayName("assign")
    class AssignTests {

        @Test
        @DisplayName("should set status to assigned and link appointment")
        void shouldSetStatusToAssignedAndLinkAppointment() {
            waitlistEntry.assign(testAppointment);

            assertThat(waitlistEntry.getStatus()).isEqualTo(WaitlistStatus.ASSIGNED);
            assertThat(waitlistEntry.getAssignedAppointment()).isEqualTo(testAppointment);
        }
    }

    @Nested
    @DisplayName("expire")
    class ExpireTests {

        @Test
        @DisplayName("should set status to expired")
        void shouldSetStatusToExpired() {
            waitlistEntry.expire();

            assertThat(waitlistEntry.getStatus()).isEqualTo(WaitlistStatus.EXPIRED);
        }
    }

    @Nested
    @DisplayName("cancel")
    class CancelTests {

        @Test
        @DisplayName("should set status to cancelled")
        void shouldSetStatusToCancelled() {
            waitlistEntry.cancel();

            assertThat(waitlistEntry.getStatus()).isEqualTo(WaitlistStatus.CANCELLED);
        }
    }

    @Nested
    @DisplayName("isActive")
    class IsActiveTests {

        @Test
        @DisplayName("should return true when status is WAITING")
        void shouldReturnTrueWhenWaiting() {
            waitlistEntry.setStatus(WaitlistStatus.WAITING);

            assertThat(waitlistEntry.isActive()).isTrue();
        }

        @Test
        @DisplayName("should return true when status is NOTIFIED")
        void shouldReturnTrueWhenNotified() {
            waitlistEntry.setStatus(WaitlistStatus.NOTIFIED);

            assertThat(waitlistEntry.isActive()).isTrue();
        }

        @Test
        @DisplayName("should return false when status is ASSIGNED")
        void shouldReturnFalseWhenAssigned() {
            waitlistEntry.setStatus(WaitlistStatus.ASSIGNED);

            assertThat(waitlistEntry.isActive()).isFalse();
        }

        @Test
        @DisplayName("should return false when status is EXPIRED")
        void shouldReturnFalseWhenExpired() {
            waitlistEntry.setStatus(WaitlistStatus.EXPIRED);

            assertThat(waitlistEntry.isActive()).isFalse();
        }

        @Test
        @DisplayName("should return false when status is CANCELLED")
        void shouldReturnFalseWhenCancelled() {
            waitlistEntry.setStatus(WaitlistStatus.CANCELLED);

            assertThat(waitlistEntry.isActive()).isFalse();
        }
    }

    @Nested
    @DisplayName("lifecycle callbacks")
    class LifecycleCallbackTests {

        @Test
        @DisplayName("should set timestamps on create")
        void shouldSetTimestampsOnCreate() {
            WaitlistEntry newEntry = WaitlistEntry.builder()
                    .patient(testPatient)
                    .doctor(testDoctor)
                    .build();

            newEntry.onCreate();

            assertThat(newEntry.getCreatedAt()).isNotNull();
            assertThat(newEntry.getUpdatedAt()).isNotNull();
        }

        @Test
        @DisplayName("should update timestamp on update")
        void shouldUpdateTimestampOnUpdate() {
            waitlistEntry.onCreate();
            LocalDateTime originalUpdatedAt = waitlistEntry.getUpdatedAt();

            waitlistEntry.onUpdate();

            assertThat(waitlistEntry.getUpdatedAt()).isNotNull();
            assertThat(waitlistEntry.getUpdatedAt()).isAfterOrEqualTo(originalUpdatedAt);
        }
    }

}
