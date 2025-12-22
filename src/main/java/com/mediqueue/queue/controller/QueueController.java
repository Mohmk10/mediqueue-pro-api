package com.mediqueue.queue.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mediqueue.common.dto.ApiResponse;
import com.mediqueue.queue.dto.QueueEntryDto;
import com.mediqueue.queue.dto.QueueStateDto;
import com.mediqueue.queue.service.QueueService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/queue")
@RequiredArgsConstructor
@Tag(name = "Queue", description = "Gestion de la file d'attente temps réel")
public class QueueController {

    private final QueueService queueService;

    @PostMapping("/check-in/{appointmentId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'SECRETARY')")
    @Operation(summary = "Arrivée patient", description = "Enregistrer l'arrivée d'un patient et l'ajouter à la file")
    public ResponseEntity<ApiResponse<QueueEntryDto>> checkIn(@PathVariable UUID appointmentId) {
        QueueEntryDto result = queueService.checkIn(appointmentId);
        return ResponseEntity.ok(ApiResponse.success(result, "Arrivée enregistrée"));
    }

    @PostMapping("/call-next/{doctorId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY')")
    @Operation(summary = "Appeler le suivant", description = "Appeler le prochain patient de la file")
    public ResponseEntity<ApiResponse<QueueEntryDto>> callNextPatient(@PathVariable UUID doctorId) {
        QueueEntryDto result = queueService.callNextPatient(doctorId);
        return ResponseEntity.ok(ApiResponse.success(result, "Patient appelé"));
    }

    @PostMapping("/start/{entryId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY')")
    @Operation(summary = "Démarrer consultation", description = "Marquer le début de la consultation")
    public ResponseEntity<ApiResponse<QueueEntryDto>> startConsultation(@PathVariable UUID entryId) {
        QueueEntryDto result = queueService.startConsultation(entryId);
        return ResponseEntity.ok(ApiResponse.success(result, "Consultation démarrée"));
    }

    @PostMapping("/complete/{entryId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY')")
    @Operation(summary = "Terminer consultation", description = "Marquer la fin de la consultation")
    public ResponseEntity<ApiResponse<QueueEntryDto>> completeConsultation(@PathVariable UUID entryId) {
        QueueEntryDto result = queueService.completeConsultation(entryId);
        return ResponseEntity.ok(ApiResponse.success(result, "Consultation terminée"));
    }

    @PostMapping("/skip/{entryId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY')")
    @Operation(summary = "Passer un patient", description = "Retirer un patient de la file (absent, etc.)")
    public ResponseEntity<ApiResponse<QueueEntryDto>> skipPatient(@PathVariable UUID entryId) {
        QueueEntryDto result = queueService.skipPatient(entryId);
        return ResponseEntity.ok(ApiResponse.success(result, "Patient passé"));
    }

    @GetMapping("/state/{doctorId}")
    @Operation(summary = "État de la file", description = "Obtenir l'état complet de la file d'un médecin")
    public ResponseEntity<ApiResponse<QueueStateDto>> getQueueState(@PathVariable UUID doctorId) {
        QueueStateDto result = queueService.getQueueState(doctorId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/doctor/{doctorId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @Operation(summary = "Liste d'attente", description = "Obtenir la liste des patients en attente")
    public ResponseEntity<ApiResponse<List<QueueEntryDto>>> getDoctorQueue(@PathVariable UUID doctorId) {
        List<QueueEntryDto> result = queueService.getDoctorQueue(doctorId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'SECRETARY')")
    @Operation(summary = "Mon statut", description = "Obtenir le statut d'un patient dans la file")
    public ResponseEntity<ApiResponse<QueueEntryDto>> getPatientQueueStatus(@PathVariable UUID patientId) {
        QueueEntryDto result = queueService.getPatientQueueStatus(patientId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

}
