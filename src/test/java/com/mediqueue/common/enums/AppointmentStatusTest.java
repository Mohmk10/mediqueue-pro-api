package com.mediqueue.common.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AppointmentStatusTest {

    @Nested
    @DisplayName("canTransitionTo")
    class CanTransitionToTests {

        @Test
        @DisplayName("SCHEDULED can transition to CONFIRMED")
        void scheduledCanTransitionToConfirmed() {
            assertThat(AppointmentStatus.SCHEDULED.canTransitionTo(AppointmentStatus.CONFIRMED)).isTrue();
        }

        @Test
        @DisplayName("SCHEDULED can transition to CANCELLED")
        void scheduledCanTransitionToCancelled() {
            assertThat(AppointmentStatus.SCHEDULED.canTransitionTo(AppointmentStatus.CANCELLED)).isTrue();
        }

        @Test
        @DisplayName("SCHEDULED cannot transition to COMPLETED")
        void scheduledCannotTransitionToCompleted() {
            assertThat(AppointmentStatus.SCHEDULED.canTransitionTo(AppointmentStatus.COMPLETED)).isFalse();
        }

        @Test
        @DisplayName("CONFIRMED can transition to CHECKED_IN")
        void confirmedCanTransitionToCheckedIn() {
            assertThat(AppointmentStatus.CONFIRMED.canTransitionTo(AppointmentStatus.CHECKED_IN)).isTrue();
        }

        @Test
        @DisplayName("CONFIRMED can transition to CANCELLED")
        void confirmedCanTransitionToCancelled() {
            assertThat(AppointmentStatus.CONFIRMED.canTransitionTo(AppointmentStatus.CANCELLED)).isTrue();
        }

        @Test
        @DisplayName("CONFIRMED can transition to NO_SHOW")
        void confirmedCanTransitionToNoShow() {
            assertThat(AppointmentStatus.CONFIRMED.canTransitionTo(AppointmentStatus.NO_SHOW)).isTrue();
        }

        @Test
        @DisplayName("CHECKED_IN can transition to IN_QUEUE")
        void checkedInCanTransitionToInQueue() {
            assertThat(AppointmentStatus.CHECKED_IN.canTransitionTo(AppointmentStatus.IN_QUEUE)).isTrue();
        }

        @Test
        @DisplayName("IN_QUEUE can transition to IN_PROGRESS")
        void inQueueCanTransitionToInProgress() {
            assertThat(AppointmentStatus.IN_QUEUE.canTransitionTo(AppointmentStatus.IN_PROGRESS)).isTrue();
        }

        @Test
        @DisplayName("IN_QUEUE can transition to NO_SHOW")
        void inQueueCanTransitionToNoShow() {
            assertThat(AppointmentStatus.IN_QUEUE.canTransitionTo(AppointmentStatus.NO_SHOW)).isTrue();
        }

        @Test
        @DisplayName("IN_PROGRESS can transition to COMPLETED")
        void inProgressCanTransitionToCompleted() {
            assertThat(AppointmentStatus.IN_PROGRESS.canTransitionTo(AppointmentStatus.COMPLETED)).isTrue();
        }

        @Test
        @DisplayName("COMPLETED cannot transition to any status")
        void completedCannotTransitionToAnyStatus() {
            for (AppointmentStatus status : AppointmentStatus.values()) {
                assertThat(AppointmentStatus.COMPLETED.canTransitionTo(status)).isFalse();
            }
        }

        @Test
        @DisplayName("CANCELLED cannot transition to any status")
        void cancelledCannotTransitionToAnyStatus() {
            for (AppointmentStatus status : AppointmentStatus.values()) {
                assertThat(AppointmentStatus.CANCELLED.canTransitionTo(status)).isFalse();
            }
        }

        @Test
        @DisplayName("NO_SHOW cannot transition to any status")
        void noShowCannotTransitionToAnyStatus() {
            for (AppointmentStatus status : AppointmentStatus.values()) {
                assertThat(AppointmentStatus.NO_SHOW.canTransitionTo(status)).isFalse();
            }
        }
    }

    @Nested
    @DisplayName("isTerminal")
    class IsTerminalTests {

        @Test
        @DisplayName("COMPLETED should be terminal")
        void completedShouldBeTerminal() {
            assertThat(AppointmentStatus.COMPLETED.isTerminal()).isTrue();
        }

        @Test
        @DisplayName("CANCELLED should be terminal")
        void cancelledShouldBeTerminal() {
            assertThat(AppointmentStatus.CANCELLED.isTerminal()).isTrue();
        }

        @Test
        @DisplayName("NO_SHOW should be terminal")
        void noShowShouldBeTerminal() {
            assertThat(AppointmentStatus.NO_SHOW.isTerminal()).isTrue();
        }

        @Test
        @DisplayName("SCHEDULED should not be terminal")
        void scheduledShouldNotBeTerminal() {
            assertThat(AppointmentStatus.SCHEDULED.isTerminal()).isFalse();
        }

        @Test
        @DisplayName("IN_PROGRESS should not be terminal")
        void inProgressShouldNotBeTerminal() {
            assertThat(AppointmentStatus.IN_PROGRESS.isTerminal()).isFalse();
        }
    }

}
