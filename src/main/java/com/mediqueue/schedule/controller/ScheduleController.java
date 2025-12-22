package com.mediqueue.schedule.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mediqueue.common.dto.ApiResponse;
import com.mediqueue.schedule.dto.CreateExceptionalSlotRequest;
import com.mediqueue.schedule.dto.CreateHolidayRequest;
import com.mediqueue.schedule.dto.CreateWorkingHoursRequest;
import com.mediqueue.schedule.dto.DailyScheduleDto;
import com.mediqueue.schedule.dto.ExceptionalSlotDto;
import com.mediqueue.schedule.dto.HolidayDto;
import com.mediqueue.schedule.dto.TimeSlotDto;
import com.mediqueue.schedule.dto.WorkingHoursDto;
import com.mediqueue.schedule.service.ScheduleService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/schedules")
@RequiredArgsConstructor
@Tag(name = "Schedules", description = "Gestion des horaires et disponibilités")
public class ScheduleController {

    private final ScheduleService scheduleService;

    @PostMapping("/working-hours")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Créer des horaires de travail", description = "Définir les horaires pour un jour de la semaine")
    public ResponseEntity<ApiResponse<WorkingHoursDto>> createWorkingHours(
            @Valid @RequestBody CreateWorkingHoursRequest request) {
        WorkingHoursDto result = scheduleService.createWorkingHours(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(result, "Horaires créés avec succès"));
    }

    @PostMapping("/working-hours/bulk")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Créer des horaires en masse", description = "Définir les horaires pour plusieurs jours")
    public ResponseEntity<ApiResponse<List<WorkingHoursDto>>> createBulkWorkingHours(
            @Valid @RequestBody List<CreateWorkingHoursRequest> requests) {
        List<WorkingHoursDto> results = scheduleService.createBulkWorkingHours(requests);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(results, "Horaires créés avec succès"));
    }

    @GetMapping("/working-hours/me")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Mes horaires de travail", description = "Obtenir mes horaires de travail")
    public ResponseEntity<ApiResponse<List<WorkingHoursDto>>> getMyWorkingHours() {
        List<WorkingHoursDto> results = scheduleService.getMyWorkingHours();
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @GetMapping("/working-hours/doctor/{doctorId}")
    @Operation(summary = "Horaires d'un médecin", description = "Obtenir les horaires d'un médecin (public)")
    public ResponseEntity<ApiResponse<List<WorkingHoursDto>>> getDoctorWorkingHours(@PathVariable UUID doctorId) {
        List<WorkingHoursDto> results = scheduleService.getWorkingHours(doctorId);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @PutMapping("/working-hours/{id}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Modifier des horaires", description = "Modifier des horaires de travail")
    public ResponseEntity<ApiResponse<WorkingHoursDto>> updateWorkingHours(
            @PathVariable UUID id,
            @Valid @RequestBody CreateWorkingHoursRequest request) {
        WorkingHoursDto result = scheduleService.updateWorkingHours(id, request);
        return ResponseEntity.ok(ApiResponse.success(result, "Horaires mis à jour avec succès"));
    }

    @DeleteMapping("/working-hours/{id}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Supprimer des horaires", description = "Supprimer des horaires de travail")
    public ResponseEntity<ApiResponse<Void>> deleteWorkingHours(@PathVariable UUID id) {
        scheduleService.deleteWorkingHours(id);
        return ResponseEntity.ok(ApiResponse.success("Horaires supprimés avec succès"));
    }

    @PostMapping("/holidays")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Créer un congé", description = "Déclarer un jour de congé ou d'absence")
    public ResponseEntity<ApiResponse<HolidayDto>> createHoliday(
            @Valid @RequestBody CreateHolidayRequest request) {
        HolidayDto result = scheduleService.createHoliday(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(result, "Congé créé avec succès"));
    }

    @GetMapping("/holidays/me")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Mes congés", description = "Obtenir mes congés")
    public ResponseEntity<ApiResponse<List<HolidayDto>>> getMyHolidays() {
        List<HolidayDto> results = scheduleService.getMyHolidays();
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @GetMapping("/holidays/doctor/{doctorId}")
    @Operation(summary = "Congés d'un médecin", description = "Obtenir les congés à venir d'un médecin")
    public ResponseEntity<ApiResponse<List<HolidayDto>>> getDoctorHolidays(@PathVariable UUID doctorId) {
        List<HolidayDto> results = scheduleService.getUpcomingHolidays(doctorId);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @DeleteMapping("/holidays/{id}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Supprimer un congé", description = "Supprimer un jour de congé")
    public ResponseEntity<ApiResponse<Void>> deleteHoliday(@PathVariable UUID id) {
        scheduleService.deleteHoliday(id);
        return ResponseEntity.ok(ApiResponse.success("Congé supprimé avec succès"));
    }

    @PostMapping("/exceptional-slots")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Créer un créneau exceptionnel", description = "Ajouter ou bloquer un créneau exceptionnel")
    public ResponseEntity<ApiResponse<ExceptionalSlotDto>> createExceptionalSlot(
            @Valid @RequestBody CreateExceptionalSlotRequest request) {
        ExceptionalSlotDto result = scheduleService.createExceptionalSlot(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(result, "Créneau exceptionnel créé avec succès"));
    }

    @GetMapping("/exceptional-slots/doctor/{doctorId}")
    @Operation(summary = "Créneaux exceptionnels", description = "Obtenir les créneaux exceptionnels d'un médecin")
    public ResponseEntity<ApiResponse<List<ExceptionalSlotDto>>> getDoctorExceptionalSlots(
            @PathVariable UUID doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<ExceptionalSlotDto> results = scheduleService.getExceptionalSlots(doctorId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @DeleteMapping("/exceptional-slots/{id}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Supprimer un créneau exceptionnel", description = "Supprimer un créneau exceptionnel")
    public ResponseEntity<ApiResponse<Void>> deleteExceptionalSlot(@PathVariable UUID id) {
        scheduleService.deleteExceptionalSlot(id);
        return ResponseEntity.ok(ApiResponse.success("Créneau supprimé avec succès"));
    }

    @GetMapping("/daily/{doctorId}")
    @Operation(summary = "Agenda du jour", description = "Obtenir l'agenda d'un médecin pour un jour donné")
    public ResponseEntity<ApiResponse<DailyScheduleDto>> getDailySchedule(
            @PathVariable UUID doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        DailyScheduleDto result = scheduleService.getDailySchedule(doctorId, date);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/weekly/{doctorId}")
    @Operation(summary = "Agenda de la semaine", description = "Obtenir l'agenda d'un médecin pour une semaine")
    public ResponseEntity<ApiResponse<List<DailyScheduleDto>>> getWeeklySchedule(
            @PathVariable UUID doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate) {
        List<DailyScheduleDto> results = scheduleService.getWeeklySchedule(doctorId, startDate);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @GetMapping("/available-slots/{doctorId}")
    @Operation(summary = "Créneaux disponibles", description = "Obtenir les créneaux disponibles pour un jour")
    public ResponseEntity<ApiResponse<List<TimeSlotDto>>> getAvailableSlots(
            @PathVariable UUID doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<TimeSlotDto> results = scheduleService.getAvailableSlots(doctorId, date);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

}
