package com.mediqueue.common.util;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import lombok.experimental.UtilityClass;

@UtilityClass
public class SlotUtils {

    public static List<LocalTime> generateTimeSlots(LocalTime start, LocalTime end, int slotDurationMinutes) {
        List<LocalTime> slots = new ArrayList<>();
        LocalTime current = start;
        
        while (current.plusMinutes(slotDurationMinutes).isBefore(end) || 
               current.plusMinutes(slotDurationMinutes).equals(end)) {
            slots.add(current);
            current = current.plusMinutes(slotDurationMinutes);
        }
        
        return slots;
    }

    public static List<LocalTime> generateTimeSlotsWithBreak(LocalTime start, LocalTime end,
                                                              LocalTime breakStart, LocalTime breakEnd,
                                                              int slotDurationMinutes) {
        List<LocalTime> slots = new ArrayList<>();
        LocalTime current = start;
        
        while (current.plusMinutes(slotDurationMinutes).isBefore(end) || 
               current.plusMinutes(slotDurationMinutes).equals(end)) {
            
            LocalTime slotEnd = current.plusMinutes(slotDurationMinutes);
            
            if (breakStart != null && breakEnd != null) {
                boolean overlapsBreak = current.isBefore(breakEnd) && slotEnd.isAfter(breakStart);
                if (!overlapsBreak) {
                    slots.add(current);
                }
            } else {
                slots.add(current);
            }
            
            current = current.plusMinutes(slotDurationMinutes);
        }
        
        return slots;
    }

    public static boolean isSlotAvailable(LocalDateTime slotStart, int durationMinutes,
                                          List<LocalDateTime> existingAppointments,
                                          int appointmentDuration) {
        LocalDateTime slotEnd = slotStart.plusMinutes(durationMinutes);
        
        for (LocalDateTime existing : existingAppointments) {
            LocalDateTime existingEnd = existing.plusMinutes(appointmentDuration);
            
            boolean overlaps = slotStart.isBefore(existingEnd) && slotEnd.isAfter(existing);
            if (overlaps) {
                return false;
            }
        }
        
        return true;
    }

    public static int calculateSlotsCount(LocalTime start, LocalTime end, int slotDurationMinutes) {
        long totalMinutes = Duration.between(start, end).toMinutes();
        return (int) (totalMinutes / slotDurationMinutes);
    }

    public static LocalTime roundToNextSlot(LocalTime time, int slotDurationMinutes) {
        int minutes = time.getMinute();
        int remainder = minutes % slotDurationMinutes;
        
        if (remainder == 0) {
            return time;
        }
        
        return time.plusMinutes(slotDurationMinutes - remainder).withSecond(0).withNano(0);
    }

    public static LocalDateTime roundToNextSlot(LocalDateTime dateTime, int slotDurationMinutes) {
        LocalTime roundedTime = roundToNextSlot(dateTime.toLocalTime(), slotDurationMinutes);
        LocalDateTime result = dateTime.toLocalDate().atTime(roundedTime);
        
        if (roundedTime.isBefore(dateTime.toLocalTime())) {
            result = result.plusDays(1);
        }
        
        return result;
    }

    public static boolean isWithinWorkingHours(LocalTime time, LocalTime start, LocalTime end) {
        return !time.isBefore(start) && !time.isAfter(end);
    }

    public static boolean isWithinWorkingHours(LocalDateTime dateTime, LocalTime start, LocalTime end) {
        return isWithinWorkingHours(dateTime.toLocalTime(), start, end);
    }

}
