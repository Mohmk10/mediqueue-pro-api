package com.mediqueue.user.controller;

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

import com.mediqueue.common.dto.ApiResponse;
import com.mediqueue.common.dto.PageResponse;
import com.mediqueue.user.dto.CreateDoctorRequest;
import com.mediqueue.user.dto.DoctorDto;
import com.mediqueue.user.dto.UpdateDoctorRequest;
import com.mediqueue.user.service.DoctorService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/doctors")
@RequiredArgsConstructor
@Tag(name = "Doctors", description = "Gestion des médecins")
public class DoctorController {

    private final DoctorService doctorService;

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Créer un profil médecin", description = "Créer un profil médecin pour l'utilisateur connecté")
    public ResponseEntity<ApiResponse<DoctorDto>> createDoctor(@Valid @RequestBody CreateDoctorRequest request) {
        DoctorDto doctor = doctorService.createDoctor(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(doctor, "Profil médecin créé avec succès"));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Mon profil", description = "Obtenir le profil du médecin connecté")
    public ResponseEntity<ApiResponse<DoctorDto>> getCurrentDoctorProfile() {
        DoctorDto doctor = doctorService.getCurrentDoctorProfile();
        return ResponseEntity.ok(ApiResponse.success(doctor));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Mettre à jour mon profil", description = "Mettre à jour le profil du médecin connecté")
    public ResponseEntity<ApiResponse<DoctorDto>> updateCurrentDoctorProfile(
            @Valid @RequestBody UpdateDoctorRequest request) {
        DoctorDto doctor = doctorService.updateCurrentDoctorProfile(request);
        return ResponseEntity.ok(ApiResponse.success(doctor, "Profil mis à jour avec succès"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un médecin", description = "Obtenir un médecin par son ID (public)")
    public ResponseEntity<ApiResponse<DoctorDto>> getDoctorById(@PathVariable UUID id) {
        DoctorDto doctor = doctorService.getDoctorById(id);
        return ResponseEntity.ok(ApiResponse.success(doctor));
    }

    @GetMapping
    @Operation(summary = "Liste des médecins", description = "Obtenir la liste paginée des médecins (public)")
    public ResponseEntity<ApiResponse<PageResponse<DoctorDto>>> getAllDoctors(
            @PageableDefault(size = 20, sort = "lastName", direction = Sort.Direction.ASC) Pageable pageable) {
        PageResponse<DoctorDto> doctors = doctorService.getAllDoctors(pageable);
        return ResponseEntity.ok(ApiResponse.success(doctors));
    }

    @GetMapping("/search")
    @Operation(summary = "Rechercher des médecins", description = "Rechercher des médecins par nom ou spécialité")
    public ResponseEntity<ApiResponse<PageResponse<DoctorDto>>> searchDoctors(
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        PageResponse<DoctorDto> doctors = doctorService.searchDoctors(q, pageable);
        return ResponseEntity.ok(ApiResponse.success(doctors));
    }

    @GetMapping("/specialities")
    @Operation(summary = "Liste des spécialités", description = "Obtenir la liste des spécialités disponibles")
    public ResponseEntity<ApiResponse<List<String>>> getAllSpecialities() {
        List<String> specialities = doctorService.getAllSpecialities();
        return ResponseEntity.ok(ApiResponse.success(specialities));
    }

    @GetMapping("/speciality/{speciality}")
    @Operation(summary = "Médecins par spécialité", description = "Obtenir les médecins d'une spécialité")
    public ResponseEntity<ApiResponse<List<DoctorDto>>> getDoctorsBySpeciality(@PathVariable String speciality) {
        List<DoctorDto> doctors = doctorService.getDoctorsBySpeciality(speciality);
        return ResponseEntity.ok(ApiResponse.success(doctors));
    }

    @GetMapping("/clinic/{clinicId}")
    @Operation(summary = "Médecins par cabinet", description = "Obtenir les médecins d'un cabinet")
    public ResponseEntity<ApiResponse<List<DoctorDto>>> getDoctorsByClinic(@PathVariable UUID clinicId) {
        List<DoctorDto> doctors = doctorService.getDoctorsByClinic(clinicId);
        return ResponseEntity.ok(ApiResponse.success(doctors));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Mettre à jour un médecin", description = "Mettre à jour un médecin par son ID (admin)")
    public ResponseEntity<ApiResponse<DoctorDto>> updateDoctor(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateDoctorRequest request) {
        DoctorDto doctor = doctorService.updateDoctor(id, request);
        return ResponseEntity.ok(ApiResponse.success(doctor, "Médecin mis à jour avec succès"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer un médecin", description = "Supprimer un médecin par son ID (admin)")
    public ResponseEntity<ApiResponse<Void>> deleteDoctor(@PathVariable UUID id) {
        doctorService.deleteDoctor(id);
        return ResponseEntity.ok(ApiResponse.success("Médecin supprimé avec succès"));
    }

}
