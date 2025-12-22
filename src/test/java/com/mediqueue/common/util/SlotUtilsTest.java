package com.mediqueue.common.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SlotUtilsTest {

    @Nested
    @DisplayName("generateTimeSlots")
    class GenerateTimeSlotsTests {

        @Test
        @DisplayName("should generate correct number of slots")
        void shouldGenerateCorrectNumberOfSlots() {
            List<LocalTime> slots = SlotUtils.generateTimeSlots(
                    LocalTime.of(9, 0),
                    LocalTime.of(12, 0),
                    30
            );
            assertThat(slots).hasSize(6);
        }

        @Test
        @DisplayName("should generate slots with correct times")
        void shouldGenerateSlotsWithCorrectTimes() {
            List<LocalTime> slots = SlotUtils.generateTimeSlots(
                    LocalTime.of(9, 0),
                    LocalTime.of(10, 0),
                    30
            );
            assertThat(slots).containsExactly(
                    LocalTime.of(9, 0),
                    LocalTime.of(9, 30)
            );
        }

        @Test
        @DisplayName("should handle 15 minute slots")
        void shouldHandle15MinuteSlots() {
            List<LocalTime> slots = SlotUtils.generateTimeSlots(
                    LocalTime.of(9, 0),
                    LocalTime.of(10, 0),
                    15
            );
            assertThat(slots).hasSize(4);
        }
    }

    @Nested
    @DisplayName("generateTimeSlotsWithBreak")
    class GenerateTimeSlotsWithBreakTests {

        @Test
        @DisplayName("should exclude slots during break")
        void shouldExcludeSlotsDuringBreak() {
            List<LocalTime> slots = SlotUtils.generateTimeSlotsWithBreak(
                    LocalTime.of(9, 0),
                    LocalTime.of(14, 0),
                    LocalTime.of(12, 0),
                    LocalTime.of(13, 0),
                    30
            );
            
            assertThat(slots).doesNotContain(
                    LocalTime.of(12, 0),
                    LocalTime.of(12, 30)
            );
        }

        @Test
        @DisplayName("should include slots before and after break")
        void shouldIncludeSlotsBeforeAndAfterBreak() {
            List<LocalTime> slots = SlotUtils.generateTimeSlotsWithBreak(
                    LocalTime.of(9, 0),
                    LocalTime.of(14, 0),
                    LocalTime.of(12, 0),
                    LocalTime.of(13, 0),
                    30
            );
            
            assertThat(slots).contains(
                    LocalTime.of(9, 0),
                    LocalTime.of(11, 30),
                    LocalTime.of(13, 0),
                    LocalTime.of(13, 30)
            );
        }

        @Test
        @DisplayName("should work with null break times")
        void shouldWorkWithNullBreakTimes() {
            List<LocalTime> slots = SlotUtils.generateTimeSlotsWithBreak(
                    LocalTime.of(9, 0),
                    LocalTime.of(10, 0),
                    null,
                    null,
                    30
            );
            assertThat(slots).hasSize(2);
        }
    }

    @Nested
    @DisplayName("isSlotAvailable")
    class IsSlotAvailableTests {

        @Test
        @DisplayName("should return true when no existing appointments")
        void shouldReturnTrueWhenNoExistingAppointments() {
            LocalDateTime slotStart = LocalDateTime.of(2025, 1, 15, 10, 0);
            List<LocalDateTime> existing = List.of();
            
            assertThat(SlotUtils.isSlotAvailable(slotStart, 30, existing, 30)).isTrue();
        }

        @Test
        @DisplayName("should return false when slot overlaps with existing")
        void shouldReturnFalseWhenSlotOverlapsWithExisting() {
            LocalDateTime slotStart = LocalDateTime.of(2025, 1, 15, 10, 0);
            List<LocalDateTime> existing = List.of(
                    LocalDateTime.of(2025, 1, 15, 9, 45)
            );
            
            assertThat(SlotUtils.isSlotAvailable(slotStart, 30, existing, 30)).isFalse();
        }

        @Test
        @DisplayName("should return true when slot does not overlap")
        void shouldReturnTrueWhenSlotDoesNotOverlap() {
            LocalDateTime slotStart = LocalDateTime.of(2025, 1, 15, 10, 0);
            List<LocalDateTime> existing = List.of(
                    LocalDateTime.of(2025, 1, 15, 9, 0)
            );
            
            assertThat(SlotUtils.isSlotAvailable(slotStart, 30, existing, 30)).isTrue();
        }
    }

    @Nested
    @DisplayName("calculateSlotsCount")
    class CalculateSlotsCountTests {

        @Test
        @DisplayName("should calculate correct slots count")
        void shouldCalculateCorrectSlotsCount() {
            int count = SlotUtils.calculateSlotsCount(
                    LocalTime.of(9, 0),
                    LocalTime.of(12, 0),
                    30
            );
            assertThat(count).isEqualTo(6);
        }

        @Test
        @DisplayName("should handle different durations")
        void shouldHandleDifferentDurations() {
            int count = SlotUtils.calculateSlotsCount(
                    LocalTime.of(9, 0),
                    LocalTime.of(12, 0),
                    15
            );
            assertThat(count).isEqualTo(12);
        }
    }

    @Nested
    @DisplayName("roundToNextSlot")
    class RoundToNextSlotTests {

        @Test
        @DisplayName("should not round when already on slot boundary")
        void shouldNotRoundWhenAlreadyOnSlotBoundary() {
            LocalTime time = LocalTime.of(10, 0);
            assertThat(SlotUtils.roundToNextSlot(time, 30)).isEqualTo(LocalTime.of(10, 0));
        }

        @Test
        @DisplayName("should round up to next slot")
        void shouldRoundUpToNextSlot() {
            LocalTime time = LocalTime.of(10, 15);
            assertThat(SlotUtils.roundToNextSlot(time, 30)).isEqualTo(LocalTime.of(10, 30));
        }

        @Test
        @DisplayName("should handle 15 minute slots")
        void shouldHandle15MinuteSlots() {
            LocalTime time = LocalTime.of(10, 7);
            assertThat(SlotUtils.roundToNextSlot(time, 15)).isEqualTo(LocalTime.of(10, 15));
        }
    }

    @Nested
    @DisplayName("isWithinWorkingHours")
    class IsWithinWorkingHoursTests {

        @Test
        @DisplayName("should return true when within working hours")
        void shouldReturnTrueWhenWithinWorkingHours() {
            LocalTime time = LocalTime.of(10, 0);
            assertThat(SlotUtils.isWithinWorkingHours(time, LocalTime.of(9, 0), LocalTime.of(17, 0))).isTrue();
        }

        @Test
        @DisplayName("should return false when before working hours")
        void shouldReturnFalseWhenBeforeWorkingHours() {
            LocalTime time = LocalTime.of(8, 0);
            assertThat(SlotUtils.isWithinWorkingHours(time, LocalTime.of(9, 0), LocalTime.of(17, 0))).isFalse();
        }

        @Test
        @DisplayName("should return false when after working hours")
        void shouldReturnFalseWhenAfterWorkingHours() {
            LocalTime time = LocalTime.of(18, 0);
            assertThat(SlotUtils.isWithinWorkingHours(time, LocalTime.of(9, 0), LocalTime.of(17, 0))).isFalse();
        }

        @Test
        @DisplayName("should return true at start boundary")
        void shouldReturnTrueAtStartBoundary() {
            LocalTime time = LocalTime.of(9, 0);
            assertThat(SlotUtils.isWithinWorkingHours(time, LocalTime.of(9, 0), LocalTime.of(17, 0))).isTrue();
        }

        @Test
        @DisplayName("should return true at end boundary")
        void shouldReturnTrueAtEndBoundary() {
            LocalTime time = LocalTime.of(17, 0);
            assertThat(SlotUtils.isWithinWorkingHours(time, LocalTime.of(9, 0), LocalTime.of(17, 0))).isTrue();
        }
    }

}
