package com.mediqueue.reminder.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mediqueue.appointment.entity.Appointment;
import com.mediqueue.appointment.repository.AppointmentRepository;
import com.mediqueue.common.enums.ReminderChannel;
import com.mediqueue.common.enums.ReminderStatus;
import com.mediqueue.common.enums.ReminderType;
import com.mediqueue.common.exception.BusinessException;
import com.mediqueue.common.exception.ErrorCode;
import com.mediqueue.common.exception.ResourceNotFoundException;
import com.mediqueue.reminder.dto.NotificationPreferencesDto;
import com.mediqueue.reminder.dto.ReminderDto;
import com.mediqueue.reminder.dto.UpdateNotificationPreferencesRequest;
import com.mediqueue.reminder.entity.NotificationPreferences;
import com.mediqueue.reminder.entity.Reminder;
import com.mediqueue.reminder.mapper.ReminderMapper;
import com.mediqueue.reminder.repository.NotificationPreferencesRepository;
import com.mediqueue.reminder.repository.ReminderRepository;
import com.mediqueue.security.entity.User;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReminderService {

    private final ReminderRepository reminderRepository;
    private final NotificationPreferencesRepository preferencesRepository;
    private final AppointmentRepository appointmentRepository;
    private final ReminderMapper reminderMapper;
    private final NotificationSenderService notificationSenderService;

    @Transactional
    public List<ReminderDto> createRemindersForAppointment(UUID appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.APPOINTMENT_NOT_FOUND));

        User user = appointment.getPatient().getUser();
        NotificationPreferences prefs = getOrCreatePreferences(user);

        List<Reminder> reminders = new ArrayList<>();
        LocalDateTime appointmentTime = appointment.getScheduledAt();

        if (prefs.getReminder48h() && appointmentTime.minusHours(48).isAfter(LocalDateTime.now())) {
            reminders.add(createReminder(appointment, ReminderType.REMINDER_48H, 
                    getPreferredChannel(prefs), appointmentTime.minusHours(48)));
        }

        if (prefs.getReminder24h() && appointmentTime.minusHours(24).isAfter(LocalDateTime.now())) {
            reminders.add(createReminder(appointment, ReminderType.REMINDER_24H, 
                    getPreferredChannel(prefs), appointmentTime.minusHours(24)));
        }

        if (prefs.getReminder2h() && appointmentTime.minusHours(2).isAfter(LocalDateTime.now())) {
            reminders.add(createReminder(appointment, ReminderType.REMINDER_2H, 
                    ReminderChannel.PUSH, appointmentTime.minusHours(2)));
        }

        reminders.add(createReminder(appointment, ReminderType.CONFIRMATION, 
                ReminderChannel.EMAIL, LocalDateTime.now()));

        List<Reminder> savedReminders = reminderRepository.saveAll(reminders);
        log.info("Created {} reminders for appointment {}", savedReminders.size(), appointmentId);

        return savedReminders.stream()
                .map(reminderMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReminderDto> getRemindersForAppointment(UUID appointmentId) {
        return reminderRepository.findByAppointmentId(appointmentId).stream()
                .map(reminderMapper::toDto)
                .toList();
    }

    @Transactional
    public ReminderDto sendReminder(UUID reminderId) {
        Reminder reminder = reminderRepository.findById(reminderId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.REMINDER_NOT_FOUND));

        if (reminder.getStatus() == ReminderStatus.SENT || 
            reminder.getStatus() == ReminderStatus.DELIVERED) {
            throw new BusinessException(ErrorCode.REMINDER_ALREADY_SENT);
        }

        try {
            notificationSenderService.send(reminder);
            reminder.markAsSent();
            log.info("Reminder sent: {} via {}", reminderId, reminder.getChannel());
        } catch (Exception e) {
            reminder.markAsFailed(e.getMessage());
            log.error("Failed to send reminder {}: {}", reminderId, e.getMessage());
        }

        return reminderMapper.toDto(reminderRepository.save(reminder));
    }

    @Transactional
    public void cancelRemindersForAppointment(UUID appointmentId) {
        reminderRepository.cancelPendingByAppointmentId(appointmentId);
        log.info("Cancelled pending reminders for appointment {}", appointmentId);
    }

    @Transactional(readOnly = true)
    public NotificationPreferencesDto getMyPreferences() {
        User user = getCurrentUser();
        NotificationPreferences prefs = getOrCreatePreferences(user);
        return reminderMapper.toDto(prefs);
    }

    @Transactional
    public NotificationPreferencesDto updateMyPreferences(UpdateNotificationPreferencesRequest request) {
        User user = getCurrentUser();
        NotificationPreferences prefs = getOrCreatePreferences(user);

        reminderMapper.updateEntity(request, prefs);
        prefs = preferencesRepository.save(prefs);

        log.info("Updated notification preferences for user {}", user.getId());
        return reminderMapper.toDto(prefs);
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void processScheduledReminders() {
        List<Reminder> dueReminders = reminderRepository.findDueReminders(LocalDateTime.now());

        for (Reminder reminder : dueReminders) {
            try {
                NotificationPreferences prefs = preferencesRepository
                        .findByUserId(reminder.getAppointment().getPatient().getUser().getId())
                        .orElse(null);

                if (prefs != null && prefs.isInQuietHours(LocalDateTime.now().toLocalTime())) {
                    log.debug("Skipping reminder {} during quiet hours", reminder.getId());
                    continue;
                }

                notificationSenderService.send(reminder);
                reminder.markAsSent();
                reminderRepository.save(reminder);
                log.info("Processed scheduled reminder: {}", reminder.getId());
            } catch (Exception e) {
                reminder.markAsFailed(e.getMessage());
                reminderRepository.save(reminder);
                log.error("Failed to process reminder {}: {}", reminder.getId(), e.getMessage());
            }
        }
    }

    private Reminder createReminder(Appointment appointment, ReminderType type, 
                                    ReminderChannel channel, LocalDateTime scheduledAt) {
        return Reminder.builder()
                .appointment(appointment)
                .type(type)
                .channel(channel)
                .scheduledAt(scheduledAt)
                .status(ReminderStatus.PENDING)
                .build();
    }

    private ReminderChannel getPreferredChannel(NotificationPreferences prefs) {
        if (prefs.getSmsEnabled()) return ReminderChannel.SMS;
        if (prefs.getEmailEnabled()) return ReminderChannel.EMAIL;
        if (prefs.getPushEnabled()) return ReminderChannel.PUSH;
        if (prefs.getWhatsappEnabled()) return ReminderChannel.WHATSAPP;
        return ReminderChannel.EMAIL;
    }

    private NotificationPreferences getOrCreatePreferences(User user) {
        return preferencesRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    NotificationPreferences newPrefs = NotificationPreferences.createDefault(user);
                    return preferencesRepository.save(newPrefs);
                });
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

}
