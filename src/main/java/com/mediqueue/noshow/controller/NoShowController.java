package com.mediqueue.noshow.controller;

import java.math.BigDecimal;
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
import com.mediqueue.noshow.dto.NoShowPredictionDto;
import com.mediqueue.noshow.dto.PatientBehaviorDto;
import com.mediqueue.noshow.service.NoShowPredictorService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/noshow")
@RequiredArgsConstructor
@Tag(name = "No-Show Prediction", description = "Prédiction des absences patients")
public class NoShowController {

    private final NoShowPredictorService noShowService;

    @PostMapping("/predict/{appointmentId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @Operation(summary = "Prédire absence", description = "Calculer la probabilité d'absence pour un rendez-vous")
    public ResponseEntity<ApiResponse<NoShowPredictionDto>> predict(@PathVariable UUID appointmentId) {
        NoShowPredictionDto result = noShowService.predictNoShow(appointmentId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/prediction/{appointmentId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @Operation(summary = "Obtenir prédiction", description = "Obtenir la prédiction d'un rendez-vous")
    public ResponseEntity<ApiResponse<NoShowPredictionDto>> getPrediction(@PathVariable UUID appointmentId) {
        NoShowPredictionDto result = noShowService.getPrediction(appointmentId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/high-risk")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Rendez-vous à risque", description = "Obtenir les rendez-vous à haut risque d'absence")
    public ResponseEntity<ApiResponse<List<NoShowPredictionDto>>> getHighRiskAppointments() {
        List<NoShowPredictionDto> result = noShowService.getHighRiskAppointments();
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/patient/{patientId}/behavior")
    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @Operation(summary = "Comportement patient", description = "Obtenir l'historique de comportement d'un patient")
    public ResponseEntity<ApiResponse<PatientBehaviorDto>> getPatientBehavior(@PathVariable UUID patientId) {
        PatientBehaviorDto result = noShowService.getPatientBehavior(patientId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/accuracy")
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    @Operation(summary = "Précision du modèle", description = "Obtenir la précision du modèle de prédiction")
    public ResponseEntity<ApiResponse<BigDecimal>> getModelAccuracy() {
        BigDecimal accuracy = noShowService.getModelAccuracy();
        return ResponseEntity.ok(ApiResponse.success(accuracy));
    }

}
