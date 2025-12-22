package com.mediqueue.waitlist.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mediqueue.common.dto.ApiResponse;
import com.mediqueue.waitlist.dto.CreateWaitlistRequest;
import com.mediqueue.waitlist.dto.WaitlistEntryDto;
import com.mediqueue.waitlist.service.WaitlistService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/waitlist")
@RequiredArgsConstructor
@Tag(name = "Waitlist", description = "Gestion de la liste d'attente")
public class WaitlistController {

    private final WaitlistService waitlistService;

    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "S'inscrire", description = "S'inscrire sur la liste d'attente d'un médecin")
    public ResponseEntity<ApiResponse<WaitlistEntryDto>> addToWaitlist(
            @Valid @RequestBody CreateWaitlistRequest request) {
        WaitlistEntryDto result = waitlistService.addToWaitlist(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(result, "Inscription sur la liste d'attente réussie"));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Mes inscriptions", description = "Obtenir mes inscriptions sur les listes d'attente")
    public ResponseEntity<ApiResponse<List<WaitlistEntryDto>>> getMyWaitlistEntries() {
        List<WaitlistEntryDto> result = waitlistService.getMyWaitlistEntries();
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/doctor/{doctorId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @Operation(summary = "Liste d'attente médecin", description = "Obtenir la liste d'attente d'un médecin")
    public ResponseEntity<ApiResponse<List<WaitlistEntryDto>>> getDoctorWaitlist(
            @PathVariable UUID doctorId) {
        List<WaitlistEntryDto> result = waitlistService.getDoctorWaitlist(doctorId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PostMapping("/{id}/notify")
    @PreAuthorize("hasAnyRole('SECRETARY', 'ADMIN')")
    @Operation(summary = "Notifier patient", description = "Notifier un patient qu'un créneau est disponible")
    public ResponseEntity<ApiResponse<WaitlistEntryDto>> notifyPatient(
            @PathVariable UUID id,
            @RequestParam UUID appointmentId) {
        WaitlistEntryDto result = waitlistService.notifyPatient(id, appointmentId);
        return ResponseEntity.ok(ApiResponse.success(result, "Patient notifié"));
    }

    @PostMapping("/{id}/accept")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Accepter créneau", description = "Accepter le créneau proposé")
    public ResponseEntity<ApiResponse<WaitlistEntryDto>> acceptSlot(
            @PathVariable UUID id,
            @RequestParam UUID appointmentId) {
        WaitlistEntryDto result = waitlistService.acceptSlot(id, appointmentId);
        return ResponseEntity.ok(ApiResponse.success(result, "Créneau accepté"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'SECRETARY', 'ADMIN')")
    @Operation(summary = "Annuler inscription", description = "Annuler une inscription sur la liste d'attente")
    public ResponseEntity<ApiResponse<Void>> cancelWaitlistEntry(@PathVariable UUID id) {
        waitlistService.cancelWaitlistEntry(id);
        return ResponseEntity.ok(ApiResponse.success("Inscription annulée"));
    }

    @GetMapping("/doctor/{doctorId}/count")
    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @Operation(summary = "Nombre en attente", description = "Obtenir le nombre de patients en attente")
    public ResponseEntity<ApiResponse<Long>> countWaiting(@PathVariable UUID doctorId) {
        long count = waitlistService.countWaiting(doctorId);
        return ResponseEntity.ok(ApiResponse.success(count));
    }

}
