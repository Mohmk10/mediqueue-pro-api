package com.mediqueue.appointment.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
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

import com.mediqueue.appointment.dto.AppointmentDto;
import com.mediqueue.appointment.dto.AppointmentHistoryDto;
import com.mediqueue.appointment.dto.CancelAppointmentRequest;
import com.mediqueue.appointment.dto.ChangeStatusRequest;
import com.mediqueue.appointment.dto.CreateAppointmentRequest;
import com.mediqueue.appointment.dto.UpdateAppointmentRequest;
import com.mediqueue.appointment.service.AppointmentService;
import com.mediqueue.common.dto.ApiResponse;
import com.mediqueue.common.dto.PageResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointments", description = "Gestion des rendez-vous")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Prendre rendez-vous", description = "Créer un nouveau rendez-vous")
    public ResponseEntity<ApiResponse<AppointmentDto>> createAppointment(
            @Valid @RequestBody CreateAppointmentRequest request) {
        AppointmentDto result = appointmentService.createAppointment(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(result, "Rendez-vous créé avec succès"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Obtenir un rendez-vous", description = "Obtenir les détails d'un rendez-vous")
    public ResponseEntity<ApiResponse<AppointmentDto>> getAppointmentById(@PathVariable UUID id) {
        AppointmentDto result = appointmentService.getAppointmentById(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Mes rendez-vous", description = "Obtenir la liste de mes rendez-vous")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentDto>>> getMyAppointments(
            @PageableDefault(size = 10, sort = "scheduledAt", direction = Sort.Direction.DESC) Pageable pageable) {
        PageResponse<AppointmentDto> result = appointmentService.getMyAppointments(pageable);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/me/upcoming")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Mes prochains rendez-vous", description = "Obtenir mes rendez-vous à venir")
    public ResponseEntity<ApiResponse<List<AppointmentDto>>> getMyUpcomingAppointments() {
        List<AppointmentDto> result = appointmentService.getMyUpcomingAppointments();
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/doctor/{doctorId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @Operation(summary = "Rendez-vous d'un médecin", description = "Obtenir les rendez-vous d'un médecin")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentDto>>> getDoctorAppointments(
            @PathVariable UUID doctorId,
            @PageableDefault(size = 20) Pageable pageable) {
        PageResponse<AppointmentDto> result = appointmentService.getDoctorAppointments(doctorId, pageable);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/doctor/{doctorId}/daily")
    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @Operation(summary = "Rendez-vous du jour", description = "Obtenir les rendez-vous d'un médecin pour un jour")
    public ResponseEntity<ApiResponse<List<AppointmentDto>>> getDoctorDailyAppointments(
            @PathVariable UUID doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<AppointmentDto> result = appointmentService.getDoctorDailyAppointments(doctorId, date);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'SECRETARY', 'ADMIN')")
    @Operation(summary = "Modifier un rendez-vous", description = "Modifier un rendez-vous existant")
    public ResponseEntity<ApiResponse<AppointmentDto>> updateAppointment(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAppointmentRequest request) {
        AppointmentDto result = appointmentService.updateAppointment(id, request);
        return ResponseEntity.ok(ApiResponse.success(result, "Rendez-vous modifié avec succès"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'SECRETARY', 'ADMIN')")
    @Operation(summary = "Annuler un rendez-vous", description = "Annuler un rendez-vous")
    public ResponseEntity<ApiResponse<AppointmentDto>> cancelAppointment(
            @PathVariable UUID id,
            @Valid @RequestBody CancelAppointmentRequest request) {
        AppointmentDto result = appointmentService.cancelAppointment(id, request);
        return ResponseEntity.ok(ApiResponse.success(result, "Rendez-vous annulé avec succès"));
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasAnyRole('PATIENT', 'SECRETARY')")
    @Operation(summary = "Confirmer un rendez-vous", description = "Confirmer la présence au rendez-vous")
    public ResponseEntity<ApiResponse<AppointmentDto>> confirmAppointment(@PathVariable UUID id) {
        AppointmentDto result = appointmentService.confirmAppointment(id);
        return ResponseEntity.ok(ApiResponse.success(result, "Rendez-vous confirmé"));
    }

    @PostMapping("/{id}/check-in")
    @PreAuthorize("hasAnyRole('SECRETARY', 'ADMIN')")
    @Operation(summary = "Enregistrer l'arrivée", description = "Marquer l'arrivée du patient")
    public ResponseEntity<ApiResponse<AppointmentDto>> checkInAppointment(@PathVariable UUID id) {
        AppointmentDto result = appointmentService.checkInAppointment(id);
        return ResponseEntity.ok(ApiResponse.success(result, "Arrivée enregistrée"));
    }

    @PostMapping("/{id}/start")
    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY')")
    @Operation(summary = "Démarrer la consultation", description = "Marquer le début de la consultation")
    public ResponseEntity<ApiResponse<AppointmentDto>> startAppointment(@PathVariable UUID id) {
        AppointmentDto result = appointmentService.startAppointment(id);
        return ResponseEntity.ok(ApiResponse.success(result, "Consultation démarrée"));
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Terminer la consultation", description = "Marquer la fin de la consultation")
    public ResponseEntity<ApiResponse<AppointmentDto>> completeAppointment(
            @PathVariable UUID id,
            @RequestParam(required = false) String notes) {
        AppointmentDto result = appointmentService.completeAppointment(id, notes);
        return ResponseEntity.ok(ApiResponse.success(result, "Consultation terminée"));
    }

    @PostMapping("/{id}/no-show")
    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY')")
    @Operation(summary = "Marquer absent", description = "Marquer le patient comme absent")
    public ResponseEntity<ApiResponse<AppointmentDto>> markAsNoShow(@PathVariable UUID id) {
        AppointmentDto result = appointmentService.markAsNoShow(id);
        return ResponseEntity.ok(ApiResponse.success(result, "Patient marqué absent"));
    }

    @PostMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @Operation(summary = "Changer le statut", description = "Changer manuellement le statut d'un rendez-vous")
    public ResponseEntity<ApiResponse<AppointmentDto>> changeStatus(
            @PathVariable UUID id,
            @Valid @RequestBody ChangeStatusRequest request) {
        AppointmentDto result = appointmentService.changeStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success(result, "Statut modifié"));
    }

    @GetMapping("/{id}/history")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Historique du rendez-vous", description = "Obtenir l'historique des changements")
    public ResponseEntity<ApiResponse<List<AppointmentHistoryDto>>> getAppointmentHistory(
            @PathVariable UUID id) {
        List<AppointmentHistoryDto> result = appointmentService.getAppointmentHistory(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

}
