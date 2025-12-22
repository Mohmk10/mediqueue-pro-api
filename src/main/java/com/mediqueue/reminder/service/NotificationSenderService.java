package com.mediqueue.reminder.service;

import org.springframework.stereotype.Service;

import com.mediqueue.common.enums.ReminderChannel;
import com.mediqueue.reminder.entity.Reminder;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class NotificationSenderService {

    public void send(Reminder reminder) {
        switch (reminder.getChannel()) {
            case EMAIL -> sendEmail(reminder);
            case SMS -> sendSms(reminder);
            case PUSH -> sendPush(reminder);
            case WHATSAPP -> sendWhatsApp(reminder);
        }
    }

    private void sendEmail(Reminder reminder) {
        String patientEmail = reminder.getAppointment().getPatient().getUser().getEmail();
        String doctorName = reminder.getAppointment().getDoctor().getFullName();
        String appointmentTime = reminder.getAppointment().getScheduledAt().toString();

        String subject = buildEmailSubject(reminder);
        String body = buildEmailBody(reminder, doctorName, appointmentTime);

        log.info("[EMAIL] To: {} | Subject: {} | Body: {}", patientEmail, subject, body);
    }

    private void sendSms(Reminder reminder) {
        String patientPhone = reminder.getAppointment().getPatient().getUser().getPhone();
        String message = buildSmsMessage(reminder);

        log.info("[SMS] To: {} | Message: {}", patientPhone, message);
    }

    private void sendPush(Reminder reminder) {
        String userId = reminder.getAppointment().getPatient().getUser().getId().toString();
        String title = buildPushTitle(reminder);
        String body = buildPushBody(reminder);

        log.info("[PUSH] UserId: {} | Title: {} | Body: {}", userId, title, body);
    }

    private void sendWhatsApp(Reminder reminder) {
        String patientPhone = reminder.getAppointment().getPatient().getUser().getPhone();
        String message = buildWhatsAppMessage(reminder);

        log.info("[WHATSAPP] To: {} | Message: {}", patientPhone, message);
    }

    private String buildEmailSubject(Reminder reminder) {
        return switch (reminder.getType()) {
            case CONFIRMATION -> "Confirmation de votre rendez-vous médical";
            case REMINDER_48H -> "Rappel: Votre rendez-vous dans 48 heures";
            case REMINDER_24H -> "Rappel: Votre rendez-vous demain";
            case REMINDER_2H -> "Rappel: Votre rendez-vous dans 2 heures";
            case QUEUE_TURN -> "C'est bientôt votre tour !";
        };
    }

    private String buildEmailBody(Reminder reminder, String doctorName, String appointmentTime) {
        return switch (reminder.getType()) {
            case CONFIRMATION -> String.format(
                    "Votre rendez-vous avec %s est confirmé pour le %s. " +
                    "Merci de confirmer votre présence.", doctorName, appointmentTime);
            case REMINDER_48H, REMINDER_24H, REMINDER_2H -> String.format(
                    "Rappel pour votre rendez-vous avec %s prévu le %s. " +
                    "N'oubliez pas de confirmer votre présence.", doctorName, appointmentTime);
            case QUEUE_TURN -> "Préparez-vous, c'est bientôt votre tour pour la consultation.";
        };
    }

    private String buildSmsMessage(Reminder reminder) {
        String doctorName = reminder.getAppointment().getDoctor().getLastName();
        String time = reminder.getAppointment().getScheduledAt().toLocalTime().toString();
        
        return switch (reminder.getType()) {
            case CONFIRMATION -> String.format("MediQueue: RDV confirmé avec Dr %s à %s", doctorName, time);
            case REMINDER_48H -> String.format("MediQueue: Rappel RDV dans 48h avec Dr %s", doctorName);
            case REMINDER_24H -> String.format("MediQueue: Rappel RDV demain avec Dr %s à %s", doctorName, time);
            case REMINDER_2H -> String.format("MediQueue: RDV dans 2h avec Dr %s", doctorName);
            case QUEUE_TURN -> "MediQueue: C'est bientôt votre tour!";
        };
    }

    private String buildPushTitle(Reminder reminder) {
        return switch (reminder.getType()) {
            case CONFIRMATION -> "RDV Confirmé ✓";
            case REMINDER_48H -> "Rappel RDV (48h)";
            case REMINDER_24H -> "Rappel RDV (24h)";
            case REMINDER_2H -> "RDV dans 2h ⏰";
            case QUEUE_TURN -> "C'est votre tour! 🏥";
        };
    }

    private String buildPushBody(Reminder reminder) {
        String doctorName = reminder.getAppointment().getDoctor().getLastName();
        return switch (reminder.getType()) {
            case CONFIRMATION -> "Votre rendez-vous est confirmé";
            case REMINDER_48H, REMINDER_24H, REMINDER_2H -> "N'oubliez pas votre RDV avec Dr " + doctorName;
            case QUEUE_TURN -> "Préparez-vous pour votre consultation";
        };
    }

    private String buildWhatsAppMessage(Reminder reminder) {
        return buildSmsMessage(reminder);
    }

}
