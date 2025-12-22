package com.mediqueue.preconsultation.controller;

import java.util.List;
import java.util.UUID;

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
import org.springframework.web.bind.annotation.RestController;

import com.mediqueue.common.dto.ApiResponse;
import com.mediqueue.preconsultation.dto.CreateFormTemplateRequest;
import com.mediqueue.preconsultation.dto.FormTemplateDto;
import com.mediqueue.preconsultation.dto.PreconsultationFormDto;
import com.mediqueue.preconsultation.dto.SubmitPreconsultationRequest;
import com.mediqueue.preconsultation.service.PreconsultationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/preconsultation")
@RequiredArgsConstructor
@Tag(name = "Pre-consultation", description = "Gestion des formulaires de pré-consultation")
public class PreconsultationController {

    private final PreconsultationService preconsultationService;

    @PostMapping("/templates")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Créer un modèle", description = "Créer un modèle de formulaire")
    public ResponseEntity<ApiResponse<FormTemplateDto>> createTemplate(
            @Valid @RequestBody CreateFormTemplateRequest request) {
        FormTemplateDto result = preconsultationService.createTemplate(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(result, "Modèle créé avec succès"));
    }

    @GetMapping("/templates/me")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Mes modèles", description = "Obtenir mes modèles de formulaires")
    public ResponseEntity<ApiResponse<List<FormTemplateDto>>> getMyTemplates() {
        List<FormTemplateDto> result = preconsultationService.getMyTemplates();
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/templates/appointment/{appointmentId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'SECRETARY')")
    @Operation(summary = "Modèles pour RDV", description = "Obtenir les modèles disponibles pour un rendez-vous")
    public ResponseEntity<ApiResponse<List<FormTemplateDto>>> getTemplatesForAppointment(
            @PathVariable UUID appointmentId) {
        List<FormTemplateDto> result = preconsultationService.getTemplatesForAppointment(appointmentId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/templates/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Obtenir un modèle", description = "Obtenir un modèle de formulaire par ID")
    public ResponseEntity<ApiResponse<FormTemplateDto>> getTemplate(@PathVariable UUID id) {
        FormTemplateDto result = preconsultationService.getTemplateById(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @DeleteMapping("/templates/{id}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Supprimer un modèle", description = "Désactiver un modèle de formulaire")
    public ResponseEntity<ApiResponse<Void>> deleteTemplate(@PathVariable UUID id) {
        preconsultationService.deleteTemplate(id);
        return ResponseEntity.ok(ApiResponse.success("Modèle supprimé avec succès"));
    }

    @PutMapping("/forms/{appointmentId}")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Remplir le formulaire", description = "Créer ou mettre à jour le formulaire de pré-consultation")
    public ResponseEntity<ApiResponse<PreconsultationFormDto>> saveForm(
            @PathVariable UUID appointmentId,
            @Valid @RequestBody SubmitPreconsultationRequest request) {
        PreconsultationFormDto result = preconsultationService.createOrUpdateForm(appointmentId, request);
        return ResponseEntity.ok(ApiResponse.success(result, "Formulaire enregistré"));
    }

    @PostMapping("/forms/{appointmentId}/submit")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Soumettre le formulaire", description = "Soumettre le formulaire de pré-consultation")
    public ResponseEntity<ApiResponse<PreconsultationFormDto>> submitForm(@PathVariable UUID appointmentId) {
        PreconsultationFormDto result = preconsultationService.submitForm(appointmentId);
        return ResponseEntity.ok(ApiResponse.success(result, "Formulaire soumis avec succès"));
    }

    @GetMapping("/forms/{appointmentId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Obtenir le formulaire", description = "Obtenir le formulaire de pré-consultation d'un rendez-vous")
    public ResponseEntity<ApiResponse<PreconsultationFormDto>> getForm(@PathVariable UUID appointmentId) {
        PreconsultationFormDto result = preconsultationService.getFormByAppointment(appointmentId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/forms/pending-reviews")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Formulaires à relire", description = "Obtenir les formulaires en attente de relecture")
    public ResponseEntity<ApiResponse<List<PreconsultationFormDto>>> getPendingReviews() {
        List<PreconsultationFormDto> result = preconsultationService.getPendingReviews();
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PostMapping("/forms/{appointmentId}/review")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Marquer comme relu", description = "Marquer le formulaire comme relu par le médecin")
    public ResponseEntity<ApiResponse<PreconsultationFormDto>> markAsReviewed(
            @PathVariable UUID appointmentId) {
        PreconsultationFormDto result = preconsultationService.markAsReviewed(appointmentId);
        return ResponseEntity.ok(ApiResponse.success(result, "Formulaire marqué comme relu"));
    }

    @GetMapping("/forms/pending-reviews/count")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Nombre en attente", description = "Obtenir le nombre de formulaires en attente")
    public ResponseEntity<ApiResponse<Long>> countPendingReviews() {
        long count = preconsultationService.countPendingReviews();
        return ResponseEntity.ok(ApiResponse.success(count));
    }

}
