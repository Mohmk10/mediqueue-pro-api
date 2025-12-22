package com.mediqueue.clinic.controller;

import java.util.List;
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

import com.mediqueue.clinic.dto.ClinicDto;
import com.mediqueue.clinic.dto.CreateClinicRequest;
import com.mediqueue.clinic.dto.UpdateClinicRequest;
import com.mediqueue.clinic.service.ClinicService;
import com.mediqueue.common.dto.ApiResponse;
import com.mediqueue.common.dto.PageResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/clinics")
@RequiredArgsConstructor
@Tag(name = "Clinics", description = "Gestion des cabinets médicaux")
public class ClinicController {

    private final ClinicService clinicService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Créer un cabinet", description = "Créer un nouveau cabinet médical")
    public ResponseEntity<ApiResponse<ClinicDto>> createClinic(@Valid @RequestBody CreateClinicRequest request) {
        ClinicDto clinic = clinicService.createClinic(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(clinic, "Cabinet créé avec succès"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un cabinet", description = "Obtenir un cabinet par son ID (public)")
    public ResponseEntity<ApiResponse<ClinicDto>> getClinicById(@PathVariable UUID id) {
        ClinicDto clinic = clinicService.getClinicById(id);
        return ResponseEntity.ok(ApiResponse.success(clinic));
    }

    @GetMapping
    @Operation(summary = "Liste des cabinets", description = "Obtenir la liste paginée des cabinets (public)")
    public ResponseEntity<ApiResponse<PageResponse<ClinicDto>>> getAllClinics(
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        PageResponse<ClinicDto> clinics = clinicService.getAllClinics(pageable);
        return ResponseEntity.ok(ApiResponse.success(clinics));
    }

    @GetMapping("/search")
    @Operation(summary = "Rechercher des cabinets", description = "Rechercher des cabinets par nom, ville ou adresse")
    public ResponseEntity<ApiResponse<PageResponse<ClinicDto>>> searchClinics(
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        PageResponse<ClinicDto> clinics = clinicService.searchClinics(q, pageable);
        return ResponseEntity.ok(ApiResponse.success(clinics));
    }

    @GetMapping("/cities")
    @Operation(summary = "Liste des villes", description = "Obtenir la liste des villes avec des cabinets actifs")
    public ResponseEntity<ApiResponse<List<String>>> getAllCities() {
        List<String> cities = clinicService.getAllCities();
        return ResponseEntity.ok(ApiResponse.success(cities));
    }

    @GetMapping("/city/{city}")
    @Operation(summary = "Cabinets par ville", description = "Obtenir les cabinets d'une ville")
    public ResponseEntity<ApiResponse<List<ClinicDto>>> getClinicsByCity(@PathVariable String city) {
        List<ClinicDto> clinics = clinicService.getClinicsByCity(city);
        return ResponseEntity.ok(ApiResponse.success(clinics));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Mettre à jour un cabinet", description = "Mettre à jour un cabinet par son ID")
    public ResponseEntity<ApiResponse<ClinicDto>> updateClinic(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateClinicRequest request) {
        ClinicDto clinic = clinicService.updateClinic(id, request);
        return ResponseEntity.ok(ApiResponse.success(clinic, "Cabinet mis à jour avec succès"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer un cabinet", description = "Supprimer un cabinet par son ID")
    public ResponseEntity<ApiResponse<Void>> deleteClinic(@PathVariable UUID id) {
        clinicService.deleteClinic(id);
        return ResponseEntity.ok(ApiResponse.success("Cabinet supprimé avec succès"));
    }

}
