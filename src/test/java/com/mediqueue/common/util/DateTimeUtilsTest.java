package com.mediqueue.common.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

class DateTimeUtilsTest {

    @Nested
    @DisplayName("formatDate")
    class FormatDateTests {

        @Test
        @DisplayName("should format date correctly")
        void shouldFormatDateCorrectly() {
            LocalDate date = LocalDate.of(2025, 1, 15);
            assertThat(DateTimeUtils.formatDate(date)).isEqualTo("15/01/2025");
        }

        @Test
        @DisplayName("should return null for null date")
        void shouldReturnNullForNullDate() {
            assertThat(DateTimeUtils.formatDate(null)).isNull();
        }
    }

    @Nested
    @DisplayName("formatTime")
    class FormatTimeTests {

        @Test
        @DisplayName("should format time correctly")
        void shouldFormatTimeCorrectly() {
            LocalTime time = LocalTime.of(14, 30);
            assertThat(DateTimeUtils.formatTime(time)).isEqualTo("14:30");
        }

        @Test
        @DisplayName("should return null for null time")
        void shouldReturnNullForNullTime() {
            assertThat(DateTimeUtils.formatTime(null)).isNull();
        }
    }

    @Nested
    @DisplayName("formatDateTime")
    class FormatDateTimeTests {

        @Test
        @DisplayName("should format datetime correctly")
        void shouldFormatDateTimeCorrectly() {
            LocalDateTime dateTime = LocalDateTime.of(2025, 1, 15, 14, 30);
            assertThat(DateTimeUtils.formatDateTime(dateTime)).isEqualTo("15/01/2025 14:30");
        }
    }

    @Nested
    @DisplayName("parseDate")
    class ParseDateTests {

        @Test
        @DisplayName("should parse date correctly")
        void shouldParseDateCorrectly() {
            LocalDate date = DateTimeUtils.parseDate("15/01/2025");
            assertThat(date).isEqualTo(LocalDate.of(2025, 1, 15));
        }

        @Test
        @DisplayName("should return null for null string")
        void shouldReturnNullForNullString() {
            assertThat(DateTimeUtils.parseDate(null)).isNull();
        }
    }

    @Nested
    @DisplayName("isToday")
    class IsTodayTests {

        @Test
        @DisplayName("should return true for today")
        void shouldReturnTrueForToday() {
            assertThat(DateTimeUtils.isToday(LocalDate.now())).isTrue();
        }

        @Test
        @DisplayName("should return false for yesterday")
        void shouldReturnFalseForYesterday() {
            assertThat(DateTimeUtils.isToday(LocalDate.now().minusDays(1))).isFalse();
        }

        @Test
        @DisplayName("should return false for null")
        void shouldReturnFalseForNull() {
            assertThat(DateTimeUtils.isToday(null)).isFalse();
        }
    }

    @Nested
    @DisplayName("isTomorrow")
    class IsTomorrowTests {

        @Test
        @DisplayName("should return true for tomorrow")
        void shouldReturnTrueForTomorrow() {
            assertThat(DateTimeUtils.isTomorrow(LocalDate.now().plusDays(1))).isTrue();
        }

        @Test
        @DisplayName("should return false for today")
        void shouldReturnFalseForToday() {
            assertThat(DateTimeUtils.isTomorrow(LocalDate.now())).isFalse();
        }
    }

    @Nested
    @DisplayName("isPast")
    class IsPastTests {

        @Test
        @DisplayName("should return true for past datetime")
        void shouldReturnTrueForPastDateTime() {
            LocalDateTime past = LocalDateTime.now().minusHours(1);
            assertThat(DateTimeUtils.isPast(past)).isTrue();
        }

        @Test
        @DisplayName("should return false for future datetime")
        void shouldReturnFalseForFutureDateTime() {
            LocalDateTime future = LocalDateTime.now().plusHours(1);
            assertThat(DateTimeUtils.isPast(future)).isFalse();
        }
    }

    @Nested
    @DisplayName("isFuture")
    class IsFutureTests {

        @Test
        @DisplayName("should return true for future datetime")
        void shouldReturnTrueForFutureDateTime() {
            LocalDateTime future = LocalDateTime.now().plusHours(1);
            assertThat(DateTimeUtils.isFuture(future)).isTrue();
        }

        @Test
        @DisplayName("should return false for past datetime")
        void shouldReturnFalseForPastDateTime() {
            LocalDateTime past = LocalDateTime.now().minusHours(1);
            assertThat(DateTimeUtils.isFuture(past)).isFalse();
        }
    }

    @Nested
    @DisplayName("isWithinHours")
    class IsWithinHoursTests {

        @Test
        @DisplayName("should return true for datetime within hours")
        void shouldReturnTrueForDateTimeWithinHours() {
            LocalDateTime dateTime = LocalDateTime.now().plusHours(1);
            assertThat(DateTimeUtils.isWithinHours(dateTime, 2)).isTrue();
        }

        @Test
        @DisplayName("should return false for datetime beyond hours")
        void shouldReturnFalseForDateTimeBeyondHours() {
            LocalDateTime dateTime = LocalDateTime.now().plusHours(3);
            assertThat(DateTimeUtils.isWithinHours(dateTime, 2)).isFalse();
        }
    }

    @Nested
    @DisplayName("minutesBetween")
    class MinutesBetweenTests {

        @Test
        @DisplayName("should calculate minutes between two datetimes")
        void shouldCalculateMinutesBetween() {
            LocalDateTime start = LocalDateTime.of(2025, 1, 1, 10, 0);
            LocalDateTime end = LocalDateTime.of(2025, 1, 1, 10, 30);
            assertThat(DateTimeUtils.minutesBetween(start, end)).isEqualTo(30);
        }
    }

    @Nested
    @DisplayName("daysBetween")
    class DaysBetweenTests {

        @Test
        @DisplayName("should calculate days between two dates")
        void shouldCalculateDaysBetween() {
            LocalDate start = LocalDate.of(2025, 1, 1);
            LocalDate end = LocalDate.of(2025, 1, 10);
            assertThat(DateTimeUtils.daysBetween(start, end)).isEqualTo(9);
        }
    }

    @Nested
    @DisplayName("getStartOfWeek")
    class GetStartOfWeekTests {

        @Test
        @DisplayName("should return Monday of the week")
        void shouldReturnMondayOfWeek() {
            LocalDate wednesday = LocalDate.of(2025, 1, 15);
            LocalDate monday = DateTimeUtils.getStartOfWeek(wednesday);
            assertThat(monday.getDayOfWeek()).isEqualTo(DayOfWeek.MONDAY);
            assertThat(monday).isEqualTo(LocalDate.of(2025, 1, 13));
        }
    }

    @Nested
    @DisplayName("getEndOfWeek")
    class GetEndOfWeekTests {

        @Test
        @DisplayName("should return Sunday of the week")
        void shouldReturnSundayOfWeek() {
            LocalDate wednesday = LocalDate.of(2025, 1, 15);
            LocalDate sunday = DateTimeUtils.getEndOfWeek(wednesday);
            assertThat(sunday.getDayOfWeek()).isEqualTo(DayOfWeek.SUNDAY);
            assertThat(sunday).isEqualTo(LocalDate.of(2025, 1, 19));
        }
    }

    @Nested
    @DisplayName("isWorkingDay")
    class IsWorkingDayTests {

        @Test
        @DisplayName("should return true for weekday")
        void shouldReturnTrueForWeekday() {
            LocalDate monday = LocalDate.of(2025, 1, 13);
            assertThat(DateTimeUtils.isWorkingDay(monday)).isTrue();
        }

        @Test
        @DisplayName("should return false for weekend")
        void shouldReturnFalseForWeekend() {
            LocalDate saturday = LocalDate.of(2025, 1, 18);
            assertThat(DateTimeUtils.isWorkingDay(saturday)).isFalse();
        }
    }

    @Nested
    @DisplayName("getDayOfWeekFrench")
    class GetDayOfWeekFrenchTests {

        @Test
        @DisplayName("should return French day name")
        void shouldReturnFrenchDayName() {
            assertThat(DateTimeUtils.getDayOfWeekFrench(DayOfWeek.MONDAY)).isEqualTo("lundi");
            assertThat(DateTimeUtils.getDayOfWeekFrench(DayOfWeek.FRIDAY)).isEqualTo("vendredi");
        }
    }

}
