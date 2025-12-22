package com.mediqueue.user.controller;

import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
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
import com.mediqueue.common.dto.PageResponse;
import com.mediqueue.user.dto.CreatePatientRequest;
import com.mediqueue.user.dto.PatientDto;
import com.mediqueue.user.dto.UpdatePatientRequest;
import com.mediqueue.user.service.PatientService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/patients")
@RequiredArgsConstructor
@Tag(name = "Patients", description = "Gestion des patients")
public class PatientController {

    private final PatientService patientService;

    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Créer un profil patient", description = "Créer un profil patient pour l'utilisateur connecté")
    public ResponseEntity<ApiResponse<PatientDto>> createPatient(@Valid @RequestBody CreatePatientRequest request) {
        PatientDto patient = patientService.createPatient(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(patient, "Profil patient créé avec succès"));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Mon profil", description = "Obtenir le profil du patient connecté")
    public ResponseEntity<ApiResponse<PatientDto>> getCurrentPatientProfile() {
        PatientDto patient = patientService.getCurrentPatientProfile();
        return ResponseEntity.ok(ApiResponse.success(patient));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Mettre à jour mon profil", description = "Mettre à jour le profil du patient connecté")
    public ResponseEntity<ApiResponse<PatientDto>> updateCurrentPatientProfile(
            @Valid @RequestBody UpdatePatientRequest request) {
        PatientDto patient = patientService.updateCurrentPatientProfile(request);
        return ResponseEntity.ok(ApiResponse.success(patient, "Profil mis à jour avec succès"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @Operation(summary = "Obtenir un patient", description = "Obtenir un patient par son ID")
    public ResponseEntity<ApiResponse<PatientDto>> getPatientById(@PathVariable UUID id) {
        PatientDto patient = patientService.getPatientById(id);
        return ResponseEntity.ok(ApiResponse.success(patient));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @Operation(summary = "Liste des patients", description = "Obtenir la liste paginée des patients")
    public ResponseEntity<ApiResponse<PageResponse<PatientDto>>> getAllPatients(
            @PageableDefault(size = 20, sort = "lastName", direction = Sort.Direction.ASC) Pageable pageable) {
        PageResponse<PatientDto> patients = patientService.getAllPatients(pageable);
        return ResponseEntity.ok(ApiResponse.success(patients));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY', 'ADMIN')")
    @Operation(summary = "Rechercher des patients", description = "Rechercher des patients par nom, email ou téléphone")
    public ResponseEntity<ApiResponse<PageResponse<PatientDto>>> searchPatients(
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        PageResponse<PatientDto> patients = patientService.searchPatients(q, pageable);
        return ResponseEntity.ok(ApiResponse.success(patients));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SECRETARY', 'ADMIN')")
    @Operation(summary = "Mettre à jour un patient", description = "Mettre à jour un patient par son ID")
    public ResponseEntity<ApiResponse<PatientDto>> updatePatient(
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePatientRequest request) {
        PatientDto patient = patientService.updatePatient(id, request);
        return ResponseEntity.ok(ApiResponse.success(patient, "Patient mis à jour avec succès"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer un patient", description = "Supprimer un patient par son ID")
    public ResponseEntity<ApiResponse<Void>> deletePatient(@PathVariable UUID id) {
        patientService.deletePatient(id);
        return ResponseEntity.ok(ApiResponse.success("Patient supprimé avec succès"));
    }

}
