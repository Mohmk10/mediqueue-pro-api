package com.mediqueue.noshow.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.mediqueue.user.entity.Patient;

class PatientBehaviorTest {

    private PatientBehavior patientBehavior;
    private Patient testPatient;

    @BeforeEach
    void setUp() {
        testPatient = Patient.builder()
                .id(UUID.randomUUID())
                .firstName("Jean")
                .lastName("Dupont")
                .build();

        patientBehavior = PatientBehavior.builder()
                .id(UUID.randomUUID())
                .patient(testPatient)
                .totalAppointments(10)
                .completedAppointments(8)
                .noShows(1)
                .lateArrivals(1)
                .cancellations(1)
                .lastMinuteCancellations(0)
                .reliabilityScore(BigDecimal.valueOf(0.8))
                .build();
    }

    @Nested
    @DisplayName("incrementTotalAppointments")
    class IncrementTotalAppointmentsTests {

        @Test
        @DisplayName("should increment total appointments")
        void shouldIncrementTotalAppointments() {
            int before = patientBehavior.getTotalAppointments();
            
            patientBehavior.incrementTotalAppointments();
            
            assertThat(patientBehavior.getTotalAppointments()).isEqualTo(before + 1);
        }
    }

    @Nested
    @DisplayName("incrementCompletedAppointments")
    class IncrementCompletedAppointmentsTests {

        @Test
        @DisplayName("should increment completed appointments")
        void shouldIncrementCompletedAppointments() {
            int before = patientBehavior.getCompletedAppointments();
            
            patientBehavior.incrementCompletedAppointments();
            
            assertThat(patientBehavior.getCompletedAppointments()).isEqualTo(before + 1);
        }
    }

    @Nested
    @DisplayName("incrementNoShows")
    class IncrementNoShowsTests {

        @Test
        @DisplayName("should increment no shows and set last no show date")
        void shouldIncrementNoShowsAndSetDate() {
            int before = patientBehavior.getNoShows();
            
            patientBehavior.incrementNoShows();
            
            assertThat(patientBehavior.getNoShows()).isEqualTo(before + 1);
            assertThat(patientBehavior.getLastNoShowDate()).isEqualTo(LocalDate.now());
        }
    }

    @Nested
    @DisplayName("incrementCancellations")
    class IncrementCancellationsTests {

        @Test
        @DisplayName("should increment cancellations without last minute")
        void shouldIncrementCancellationsWithoutLastMinute() {
            int beforeCancellations = patientBehavior.getCancellations();
            int beforeLastMinute = patientBehavior.getLastMinuteCancellations();
            
            patientBehavior.incrementCancellations(false);
            
            assertThat(patientBehavior.getCancellations()).isEqualTo(beforeCancellations + 1);
            assertThat(patientBehavior.getLastMinuteCancellations()).isEqualTo(beforeLastMinute);
        }

        @Test
        @DisplayName("should increment cancellations with last minute")
        void shouldIncrementCancellationsWithLastMinute() {
            int beforeCancellations = patientBehavior.getCancellations();
            int beforeLastMinute = patientBehavior.getLastMinuteCancellations();
            
            patientBehavior.incrementCancellations(true);
            
            assertThat(patientBehavior.getCancellations()).isEqualTo(beforeCancellations + 1);
            assertThat(patientBehavior.getLastMinuteCancellations()).isEqualTo(beforeLastMinute + 1);
        }
    }

    @Nested
    @DisplayName("incrementLateArrivals")
    class IncrementLateArrivalsTests {

        @Test
        @DisplayName("should increment late arrivals")
        void shouldIncrementLateArrivals() {
            int before = patientBehavior.getLateArrivals();
            
            patientBehavior.incrementLateArrivals();
            
            assertThat(patientBehavior.getLateArrivals()).isEqualTo(before + 1);
        }
    }

    @Nested
    @DisplayName("createForPatient")
    class CreateForPatientTests {

        @Test
        @DisplayName("should create new patient behavior with defaults")
        void shouldCreateNewPatientBehaviorWithDefaults() {
            PatientBehavior newBehavior = PatientBehavior.createForPatient(testPatient);
            
            assertThat(newBehavior.getPatient()).isEqualTo(testPatient);
            assertThat(newBehavior.getTotalAppointments()).isEqualTo(0);
            assertThat(newBehavior.getCompletedAppointments()).isEqualTo(0);
            assertThat(newBehavior.getNoShows()).isEqualTo(0);
            assertThat(newBehavior.getLateArrivals()).isEqualTo(0);
            assertThat(newBehavior.getCancellations()).isEqualTo(0);
            assertThat(newBehavior.getLastMinuteCancellations()).isEqualTo(0);
            assertThat(newBehavior.getReliabilityScore()).isEqualTo(BigDecimal.ONE);
        }
    }

    @Nested
    @DisplayName("onUpdate")
    class OnUpdateTests {

        @Test
        @DisplayName("should set updated at and recalculate reliability score")
        void shouldSetUpdatedAtAndRecalculateScore() {
            patientBehavior.onUpdate();
            
            assertThat(patientBehavior.getUpdatedAt()).isNotNull();
            assertThat(patientBehavior.getReliabilityScore()).isNotNull();
        }

        @Test
        @DisplayName("should set reliability score to 1 when no appointments")
        void shouldSetReliabilityScoreToOneWhenNoAppointments() {
            PatientBehavior newBehavior = PatientBehavior.builder()
                    .patient(testPatient)
                    .totalAppointments(0)
                    .completedAppointments(0)
                    .noShows(0)
                    .build();
            
            newBehavior.onUpdate();
            
            assertThat(newBehavior.getReliabilityScore()).isEqualTo(BigDecimal.ONE);
        }

        @Test
        @DisplayName("should calculate reliability score based on history")
        void shouldCalculateReliabilityScoreBasedOnHistory() {
            patientBehavior.setTotalAppointments(10);
            patientBehavior.setCompletedAppointments(10);
            patientBehavior.setNoShows(0);
            patientBehavior.setLastMinuteCancellations(0);
            
            patientBehavior.onUpdate();
            
            assertThat(patientBehavior.getReliabilityScore()).isEqualByComparingTo(BigDecimal.ONE);
        }

        @Test
        @DisplayName("should penalize reliability for no shows")
        void shouldPenalizeReliabilityForNoShows() {
            patientBehavior.setTotalAppointments(10);
            patientBehavior.setCompletedAppointments(8);
            patientBehavior.setNoShows(2);
            patientBehavior.setLastMinuteCancellations(0);
            
            patientBehavior.onUpdate();
            
            assertThat(patientBehavior.getReliabilityScore()).isLessThan(BigDecimal.ONE);
        }

        @Test
        @DisplayName("should not go below zero")
        void shouldNotGoBelowZero() {
            patientBehavior.setTotalAppointments(10);
            patientBehavior.setCompletedAppointments(0);
            patientBehavior.setNoShows(10);
            patientBehavior.setLastMinuteCancellations(10);
            
            patientBehavior.onUpdate();
            
            assertThat(patientBehavior.getReliabilityScore()).isGreaterThanOrEqualTo(BigDecimal.ZERO);
        }
    }

}
