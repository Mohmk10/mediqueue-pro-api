package com.mediqueue.security.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mediqueue.common.dto.ApiResponse;
import com.mediqueue.security.dto.AuthResponse;
import com.mediqueue.security.dto.LoginRequest;
import com.mediqueue.security.dto.RefreshTokenRequest;
import com.mediqueue.security.dto.RegisterRequest;
import com.mediqueue.security.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints d'authentification")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Inscription", description = "Créer un nouveau compte utilisateur")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Inscription réussie"));
    }

    @PostMapping("/login")
    @Operation(summary = "Connexion", description = "Authentifier un utilisateur")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Connexion réussie"));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rafraîchir le token", description = "Obtenir un nouveau access token via le refresh token")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Token rafraîchi"));
    }

    @PostMapping("/logout")
    @Operation(summary = "Déconnexion", description = "Déconnecter l'utilisateur et invalider ses tokens")
    public ResponseEntity<ApiResponse<Void>> logout() {
        authService.logout();
        return ResponseEntity.ok(ApiResponse.success("Déconnexion réussie"));
    }

    @GetMapping("/me")
    @Operation(summary = "Profil utilisateur", description = "Obtenir les informations de l'utilisateur connecté")
    public ResponseEntity<ApiResponse<AuthResponse.UserInfo>> getCurrentUser() {
        AuthResponse.UserInfo user = authService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(user));
    }

}
