package com.mediqueue.reminder.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mediqueue.common.dto.ApiResponse;
import com.mediqueue.reminder.dto.NotificationPreferencesDto;
import com.mediqueue.reminder.dto.ReminderDto;
import com.mediqueue.reminder.dto.UpdateNotificationPreferencesRequest;
import com.mediqueue.reminder.service.ReminderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/reminders")
@RequiredArgsConstructor
@Tag(name = "Reminders", description = "Gestion des rappels et notifications")
public class ReminderController {

    private final ReminderService reminderService;

    @PostMapping("/appointment/{appointmentId}")
    @PreAuthorize("hasAnyRole('SECRETARY', 'ADMIN')")
    @Operation(summary = "Créer des rappels", description = "Créer les rappels pour un rendez-vous")
    public ResponseEntity<ApiResponse<List<ReminderDto>>> createReminders(@PathVariable UUID appointmentId) {
        List<ReminderDto> result = reminderService.createRemindersForAppointment(appointmentId);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(result, "Rappels créés avec succès"));
    }

    @GetMapping("/appointment/{appointmentId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Rappels d'un rendez-vous", description = "Obtenir les rappels d'un rendez-vous")
    public ResponseEntity<ApiResponse<List<ReminderDto>>> getAppointmentReminders(
            @PathVariable UUID appointmentId) {
        List<ReminderDto> result = reminderService.getRemindersForAppointment(appointmentId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PostMapping("/{id}/send")
    @PreAuthorize("hasAnyRole('SECRETARY', 'ADMIN')")
    @Operation(summary = "Envoyer un rappel", description = "Envoyer manuellement un rappel")
    public ResponseEntity<ApiResponse<ReminderDto>> sendReminder(@PathVariable UUID id) {
        ReminderDto result = reminderService.sendReminder(id);
        return ResponseEntity.ok(ApiResponse.success(result, "Rappel envoyé"));
    }

    @GetMapping("/preferences/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Mes préférences", description = "Obtenir mes préférences de notification")
    public ResponseEntity<ApiResponse<NotificationPreferencesDto>> getMyPreferences() {
        NotificationPreferencesDto result = reminderService.getMyPreferences();
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PutMapping("/preferences/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Modifier mes préférences", description = "Modifier mes préférences de notification")
    public ResponseEntity<ApiResponse<NotificationPreferencesDto>> updateMyPreferences(
            @Valid @RequestBody UpdateNotificationPreferencesRequest request) {
        NotificationPreferencesDto result = reminderService.updateMyPreferences(request);
        return ResponseEntity.ok(ApiResponse.success(result, "Préférences mises à jour"));
    }

}
