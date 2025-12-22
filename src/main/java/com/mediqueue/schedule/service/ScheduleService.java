package com.mediqueue.schedule.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mediqueue.common.enums.DayOfWeek;
import com.mediqueue.common.exception.DuplicateResourceException;
import com.mediqueue.common.exception.ErrorCode;
import com.mediqueue.common.exception.ResourceNotFoundException;
import com.mediqueue.common.exception.ValidationException;
import com.mediqueue.schedule.dto.CreateExceptionalSlotRequest;
import com.mediqueue.schedule.dto.CreateHolidayRequest;
import com.mediqueue.schedule.dto.CreateWorkingHoursRequest;
import com.mediqueue.schedule.dto.DailyScheduleDto;
import com.mediqueue.schedule.dto.ExceptionalSlotDto;
import com.mediqueue.schedule.dto.HolidayDto;
import com.mediqueue.schedule.dto.TimeSlotDto;
import com.mediqueue.schedule.dto.WorkingHoursDto;
import com.mediqueue.schedule.entity.ExceptionalSlot;
import com.mediqueue.schedule.entity.Holiday;
import com.mediqueue.schedule.entity.WorkingHours;
import com.mediqueue.schedule.mapper.ScheduleMapper;
import com.mediqueue.schedule.repository.ExceptionalSlotRepository;
import com.mediqueue.schedule.repository.HolidayRepository;
import com.mediqueue.schedule.repository.WorkingHoursRepository;
import com.mediqueue.security.entity.User;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.repository.DoctorRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final WorkingHoursRepository workingHoursRepository;
    private final HolidayRepository holidayRepository;
    private final ExceptionalSlotRepository exceptionalSlotRepository;
    private final DoctorRepository doctorRepository;
    private final ScheduleMapper scheduleMapper;

    @Transactional
    public WorkingHoursDto createWorkingHours(CreateWorkingHoursRequest request) {
        Doctor doctor = getCurrentDoctor();
        validateWorkingHoursRequest(request);

        if (workingHoursRepository.existsByDoctorIdAndDayOfWeek(doctor.getId(), request.getDayOfWeek())) {
            throw new DuplicateResourceException(ErrorCode.SCHEDULE_CONFLICT);
        }

        WorkingHours workingHours = scheduleMapper.toEntity(request);
        workingHours.setDoctor(doctor);

        workingHours = workingHoursRepository.save(workingHours);
        log.info("Working hours created for doctor {} on {}", doctor.getId(), request.getDayOfWeek());

        return scheduleMapper.toDto(workingHours);
    }

    @Transactional
    public List<WorkingHoursDto> createBulkWorkingHours(List<CreateWorkingHoursRequest> requests) {
        Doctor doctor = getCurrentDoctor();
        List<WorkingHoursDto> results = new ArrayList<>();

        for (CreateWorkingHoursRequest request : requests) {
            validateWorkingHoursRequest(request);

            if (!workingHoursRepository.existsByDoctorIdAndDayOfWeek(doctor.getId(), request.getDayOfWeek())) {
                WorkingHours workingHours = scheduleMapper.toEntity(request);
                workingHours.setDoctor(doctor);
                workingHours = workingHoursRepository.save(workingHours);
                results.add(scheduleMapper.toDto(workingHours));
            }
        }

        log.info("Bulk working hours created for doctor {}: {} entries", doctor.getId(), results.size());
        return results;
    }

    @Transactional(readOnly = true)
    public List<WorkingHoursDto> getWorkingHours(UUID doctorId) {
        return workingHoursRepository.findByDoctorIdOrderByDayOfWeek(doctorId).stream()
                .map(scheduleMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WorkingHoursDto> getMyWorkingHours() {
        Doctor doctor = getCurrentDoctor();
        return getWorkingHours(doctor.getId());
    }

    @Transactional
    public WorkingHoursDto updateWorkingHours(UUID id, CreateWorkingHoursRequest request) {
        WorkingHours workingHours = workingHoursRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.WORKING_HOURS_NOT_FOUND));

        validateWorkingHoursRequest(request);
        scheduleMapper.updateEntity(request, workingHours);

        workingHours = workingHoursRepository.save(workingHours);
        log.info("Working hours updated: {}", id);

        return scheduleMapper.toDto(workingHours);
    }

    @Transactional
    public void deleteWorkingHours(UUID id) {
        if (!workingHoursRepository.existsById(id)) {
            throw new ResourceNotFoundException(ErrorCode.WORKING_HOURS_NOT_FOUND);
        }
        workingHoursRepository.deleteById(id);
        log.info("Working hours deleted: {}", id);
    }

    @Transactional
    public HolidayDto createHoliday(CreateHolidayRequest request) {
        Doctor doctor = getCurrentDoctor();
        validateHolidayRequest(request);

        if (holidayRepository.existsByDoctorIdAndDate(doctor.getId(), request.getDate())) {
            throw new DuplicateResourceException(ErrorCode.HOLIDAY_ALREADY_EXISTS);
        }

        Holiday holiday = scheduleMapper.toEntity(request);
        holiday.setDoctor(doctor);

        holiday = holidayRepository.save(holiday);
        log.info("Holiday created for doctor {} on {}", doctor.getId(), request.getDate());

        return scheduleMapper.toDto(holiday);
    }

    @Transactional(readOnly = true)
    public List<HolidayDto> getHolidays(UUID doctorId) {
        return holidayRepository.findByDoctorIdOrderByDateAsc(doctorId).stream()
                .map(scheduleMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HolidayDto> getUpcomingHolidays(UUID doctorId) {
        return holidayRepository.findUpcomingByDoctorId(doctorId, LocalDate.now()).stream()
                .map(scheduleMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HolidayDto> getMyHolidays() {
        Doctor doctor = getCurrentDoctor();
        return getHolidays(doctor.getId());
    }

    @Transactional
    public void deleteHoliday(UUID id) {
        holidayRepository.deleteById(id);
        log.info("Holiday deleted: {}", id);
    }

    @Transactional
    public ExceptionalSlotDto createExceptionalSlot(CreateExceptionalSlotRequest request) {
        Doctor doctor = getCurrentDoctor();
        validateExceptionalSlotRequest(request);

        ExceptionalSlot slot = scheduleMapper.toEntity(request);
        slot.setDoctor(doctor);

        slot = exceptionalSlotRepository.save(slot);
        log.info("Exceptional slot created for doctor {} on {}", doctor.getId(), request.getDate());

        return scheduleMapper.toDto(slot);
    }

    @Transactional(readOnly = true)
    public List<ExceptionalSlotDto> getExceptionalSlots(UUID doctorId, LocalDate startDate, LocalDate endDate) {
        return exceptionalSlotRepository.findByDoctorIdAndDateBetween(doctorId, startDate, endDate).stream()
                .map(scheduleMapper::toDto)
                .toList();
    }

    @Transactional
    public void deleteExceptionalSlot(UUID id) {
        exceptionalSlotRepository.deleteById(id);
        log.info("Exceptional slot deleted: {}", id);
    }

    @Transactional(readOnly = true)
    public DailyScheduleDto getDailySchedule(UUID doctorId, LocalDate date) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.DOCTOR_NOT_FOUND));

        DayOfWeek dayOfWeek = DayOfWeek.valueOf(date.getDayOfWeek().name());

        DailyScheduleDto.DailyScheduleDtoBuilder builder = DailyScheduleDto.builder()
                .doctorId(doctorId)
                .doctorName(doctor.getFullName())
                .date(date)
                .dayOfWeek(dayOfWeek);

        Holiday holiday = holidayRepository.findByDoctorIdAndDate(doctorId, date).orElse(null);
        if (holiday != null && holiday.getIsFullDay()) {
            return builder
                    .isWorkingDay(false)
                    .isHoliday(true)
                    .holidayReason(holiday.getReason())
                    .availableSlots(List.of())
                    .totalSlots(0)
                    .availableSlotsCount(0)
                    .build();
        }

        WorkingHours workingHours = workingHoursRepository
                .findActiveByDoctorIdAndDayOfWeek(doctorId, dayOfWeek)
                .orElse(null);

        if (workingHours == null) {
            return builder
                    .isWorkingDay(false)
                    .isHoliday(false)
                    .availableSlots(List.of())
                    .totalSlots(0)
                    .availableSlotsCount(0)
                    .build();
        }

        List<TimeSlotDto> slots = calculateAvailableSlots(doctor, date, workingHours, holiday);
        long availableCount = slots.stream().filter(TimeSlotDto::getIsAvailable).count();

        return builder
                .isWorkingDay(true)
                .isHoliday(holiday != null)
                .holidayReason(holiday != null ? holiday.getReason() : null)
                .workingHours(scheduleMapper.toDto(workingHours))
                .availableSlots(slots)
                .totalSlots(slots.size())
                .availableSlotsCount((int) availableCount)
                .build();
    }

    @Transactional(readOnly = true)
    public List<DailyScheduleDto> getWeeklySchedule(UUID doctorId, LocalDate startDate) {
        List<DailyScheduleDto> weeklySchedule = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            weeklySchedule.add(getDailySchedule(doctorId, startDate.plusDays(i)));
        }
        return weeklySchedule;
    }

    @Transactional(readOnly = true)
    public List<TimeSlotDto> getAvailableSlots(UUID doctorId, LocalDate date) {
        DailyScheduleDto schedule = getDailySchedule(doctorId, date);
        if (schedule.getAvailableSlots() == null) {
            return List.of();
        }
        return schedule.getAvailableSlots().stream()
                .filter(TimeSlotDto::getIsAvailable)
                .toList();
    }

    private List<TimeSlotDto> calculateAvailableSlots(Doctor doctor, LocalDate date, WorkingHours workingHours, Holiday partialHoliday) {
        List<TimeSlotDto> slots = new ArrayList<>();

        LocalTime currentTime = workingHours.getStartTime();
        LocalTime endTime = workingHours.getEndTime();
        int duration = workingHours.getSlotDurationMinutes();

        List<ExceptionalSlot> blockedSlots = exceptionalSlotRepository
                .findBlockedByDoctorIdAndDate(doctor.getId(), date);

        while (currentTime.plusMinutes(duration).isBefore(endTime) ||
                currentTime.plusMinutes(duration).equals(endTime)) {

            LocalTime slotEnd = currentTime.plusMinutes(duration);

            boolean isInBreak = isTimeInBreak(currentTime, slotEnd, workingHours);
            boolean isBlocked = isTimeBlocked(currentTime, slotEnd, blockedSlots);
            boolean isInPartialHoliday = isTimeInPartialHoliday(currentTime, slotEnd, partialHoliday);

            boolean isAvailable = !isInBreak && !isBlocked && !isInPartialHoliday;

            slots.add(TimeSlotDto.of(date, currentTime, slotEnd, duration, isAvailable));

            currentTime = slotEnd;
        }

        List<ExceptionalSlot> additionalSlots = exceptionalSlotRepository
                .findAvailableByDoctorIdAndDate(doctor.getId(), date);

        for (ExceptionalSlot extra : additionalSlots) {
            boolean alreadyExists = slots.stream()
                    .anyMatch(s -> s.getStartTime().equals(extra.getStartTime()));

            if (!alreadyExists) {
                int extraDuration = (int) java.time.Duration.between(extra.getStartTime(), extra.getEndTime()).toMinutes();
                slots.add(TimeSlotDto.of(date, extra.getStartTime(), extra.getEndTime(), extraDuration, true));
            }
        }

        slots.sort((a, b) -> a.getStartTime().compareTo(b.getStartTime()));

        return slots;
    }

    private boolean isTimeInBreak(LocalTime start, LocalTime end, WorkingHours workingHours) {
        if (workingHours.getBreakStart() == null || workingHours.getBreakEnd() == null) {
            return false;
        }
        return start.isBefore(workingHours.getBreakEnd()) && end.isAfter(workingHours.getBreakStart());
    }

    private boolean isTimeBlocked(LocalTime start, LocalTime end, List<ExceptionalSlot> blockedSlots) {
        for (ExceptionalSlot blocked : blockedSlots) {
            if (start.isBefore(blocked.getEndTime()) && end.isAfter(blocked.getStartTime())) {
                return true;
            }
        }
        return false;
    }

    private boolean isTimeInPartialHoliday(LocalTime start, LocalTime end, Holiday holiday) {
        if (holiday == null || holiday.getIsFullDay() || holiday.getStartTime() == null || holiday.getEndTime() == null) {
            return false;
        }
        return start.isBefore(holiday.getEndTime()) && end.isAfter(holiday.getStartTime());
    }

    private void validateWorkingHoursRequest(CreateWorkingHoursRequest request) {
        if (request.getEndTime().isBefore(request.getStartTime()) ||
                request.getEndTime().equals(request.getStartTime())) {
            throw new ValidationException("endTime", "L'heure de fin doit être après l'heure de début");
        }

        if (request.getBreakStart() != null && request.getBreakEnd() != null) {
            if (request.getBreakEnd().isBefore(request.getBreakStart())) {
                throw new ValidationException("breakEnd", "L'heure de fin de pause doit être après l'heure de début");
            }
            if (request.getBreakStart().isBefore(request.getStartTime()) ||
                    request.getBreakEnd().isAfter(request.getEndTime())) {
                throw new ValidationException("breakStart", "La pause doit être dans les heures de travail");
            }
        }
    }

    private void validateHolidayRequest(CreateHolidayRequest request) {
        if (!request.getIsFullDay()) {
            if (request.getStartTime() == null || request.getEndTime() == null) {
                throw new ValidationException("startTime", "Les heures sont obligatoires pour une absence partielle");
            }
            if (request.getEndTime().isBefore(request.getStartTime())) {
                throw new ValidationException("endTime", "L'heure de fin doit être après l'heure de début");
            }
        }
    }

    private void validateExceptionalSlotRequest(CreateExceptionalSlotRequest request) {
        if (request.getEndTime().isBefore(request.getStartTime()) ||
                request.getEndTime().equals(request.getStartTime())) {
            throw new ValidationException("endTime", "L'heure de fin doit être après l'heure de début");
        }
    }

    private Doctor getCurrentDoctor() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.DOCTOR_NOT_FOUND));
    }

}
