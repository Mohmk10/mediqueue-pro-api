package com.mediqueue.analytics.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mediqueue.analytics.dto.DailyStatsDto;
import com.mediqueue.analytics.dto.DashboardSummaryDto;
import com.mediqueue.analytics.service.AnalyticsService;
import com.mediqueue.common.dto.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Statistiques et tableaux de bord")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Tableau de bord", description = "Obtenir le résumé du tableau de bord")
    public ResponseEntity<ApiResponse<DashboardSummaryDto>> getDashboard() {
        DashboardSummaryDto result = analyticsService.getDashboardSummary();
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/today")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Stats du jour", description = "Obtenir les statistiques du jour")
    public ResponseEntity<ApiResponse<DailyStatsDto>> getTodayStats() {
        DailyStatsDto result = analyticsService.getTodayStats();
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/doctor/{doctorId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    @Operation(summary = "Stats médecin", description = "Obtenir les statistiques d'un médecin sur une période")
    public ResponseEntity<ApiResponse<List<DailyStatsDto>>> getDoctorStats(
            @PathVariable UUID doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<DailyStatsDto> result = analyticsService.getDoctorStats(doctorId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/clinic/{clinicId}")
    @PreAuthorize("hasAnyRole('SECRETARY', 'ADMIN')")
    @Operation(summary = "Stats cabinet", description = "Obtenir les statistiques d'un cabinet sur une période")
    public ResponseEntity<ApiResponse<List<DailyStatsDto>>> getClinicStats(
            @PathVariable UUID clinicId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<DailyStatsDto> result = analyticsService.getClinicStats(clinicId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

}
