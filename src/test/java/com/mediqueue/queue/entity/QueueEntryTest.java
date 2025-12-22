package com.mediqueue.queue.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.mediqueue.appointment.entity.Appointment;
import com.mediqueue.common.enums.QueueStatus;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.entity.Patient;

class QueueEntryTest {

    private QueueEntry queueEntry;
    private Appointment testAppointment;
    private Doctor testDoctor;

    @BeforeEach
    void setUp() {
        testDoctor = Doctor.builder()
                .id(UUID.randomUUID())
                .firstName("Dr")
                .lastName("Martin")
                .speciality("Généraliste")
                .build();

        Patient testPatient = Patient.builder()
                .id(UUID.randomUUID())
                .firstName("Jean")
                .lastName("Dupont")
                .build();

        testAppointment = Appointment.builder()
                .id(UUID.randomUUID())
                .patient(testPatient)
                .doctor(testDoctor)
                .scheduledAt(LocalDateTime.now())
                .build();

        queueEntry = QueueEntry.builder()
                .id(UUID.randomUUID())
                .appointment(testAppointment)
                .doctor(testDoctor)
                .position(1)
                .status(QueueStatus.WAITING)
                .checkedInAt(LocalDateTime.now())
                .estimatedWaitMinutes(15)
                .build();
    }

    @Nested
    @DisplayName("isActive")
    class IsActiveTests {

        @Test
        @DisplayName("should return true when status is WAITING")
        void shouldReturnTrueWhenWaiting() {
            queueEntry.setStatus(QueueStatus.WAITING);

            assertThat(queueEntry.isActive()).isTrue();
        }

        @Test
        @DisplayName("should return true when status is CALLED")
        void shouldReturnTrueWhenCalled() {
            queueEntry.setStatus(QueueStatus.CALLED);

            assertThat(queueEntry.isActive()).isTrue();
        }

        @Test
        @DisplayName("should return false when status is IN_CONSULTATION")
        void shouldReturnFalseWhenInConsultation() {
            queueEntry.setStatus(QueueStatus.IN_CONSULTATION);

            assertThat(queueEntry.isActive()).isFalse();
        }

        @Test
        @DisplayName("should return false when status is COMPLETED")
        void shouldReturnFalseWhenCompleted() {
            queueEntry.setStatus(QueueStatus.COMPLETED);

            assertThat(queueEntry.isActive()).isFalse();
        }

        @Test
        @DisplayName("should return false when status is SKIPPED")
        void shouldReturnFalseWhenSkipped() {
            queueEntry.setStatus(QueueStatus.SKIPPED);

            assertThat(queueEntry.isActive()).isFalse();
        }
    }

    @Nested
    @DisplayName("builder defaults")
    class BuilderDefaultsTests {

        @Test
        @DisplayName("should set default status to WAITING")
        void shouldSetDefaultStatusToWaiting() {
            QueueEntry newEntry = QueueEntry.builder()
                    .appointment(testAppointment)
                    .doctor(testDoctor)
                    .position(1)
                    .build();

            assertThat(newEntry.getStatus()).isEqualTo(QueueStatus.WAITING);
        }

        @Test
        @DisplayName("should set default checkedInAt to now")
        void shouldSetDefaultCheckedInAtToNow() {
            LocalDateTime before = LocalDateTime.now();
            
            QueueEntry newEntry = QueueEntry.builder()
                    .appointment(testAppointment)
                    .doctor(testDoctor)
                    .position(1)
                    .build();

            LocalDateTime after = LocalDateTime.now();
            
            assertThat(newEntry.getCheckedInAt()).isBetween(before, after.plusSeconds(1));
        }
    }

    @Nested
    @DisplayName("getters and setters")
    class GettersSettersTests {

        @Test
        @DisplayName("should get and set calledAt")
        void shouldGetAndSetCalledAt() {
            LocalDateTime calledAt = LocalDateTime.now();
            queueEntry.setCalledAt(calledAt);

            assertThat(queueEntry.getCalledAt()).isEqualTo(calledAt);
        }

        @Test
        @DisplayName("should get and set startedAt")
        void shouldGetAndSetStartedAt() {
            LocalDateTime startedAt = LocalDateTime.now();
            queueEntry.setStartedAt(startedAt);

            assertThat(queueEntry.getStartedAt()).isEqualTo(startedAt);
        }

        @Test
        @DisplayName("should get and set completedAt")
        void shouldGetAndSetCompletedAt() {
            LocalDateTime completedAt = LocalDateTime.now();
            queueEntry.setCompletedAt(completedAt);

            assertThat(queueEntry.getCompletedAt()).isEqualTo(completedAt);
        }

        @Test
        @DisplayName("should get and set notes")
        void shouldGetAndSetNotes() {
            queueEntry.setNotes("Patient préfère attendre debout");

            assertThat(queueEntry.getNotes()).isEqualTo("Patient préfère attendre debout");
        }

        @Test
        @DisplayName("should get and set estimatedWaitMinutes")
        void shouldGetAndSetEstimatedWaitMinutes() {
            queueEntry.setEstimatedWaitMinutes(30);

            assertThat(queueEntry.getEstimatedWaitMinutes()).isEqualTo(30);
        }
    }

}
