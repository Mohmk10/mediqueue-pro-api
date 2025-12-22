package com.mediqueue.user.dto;

import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateDoctorRequest {

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(min = 2, max = 100, message = "Le prénom doit contenir entre 2 et 100 caractères")
    private String firstName;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
    private String lastName;

    @NotBlank(message = "La spécialité est obligatoire")
    @Size(max = 100, message = "La spécialité ne peut pas dépasser 100 caractères")
    private String speciality;

    @NotBlank(message = "Le numéro de licence est obligatoire")
    @Size(max = 50, message = "Le numéro de licence ne peut pas dépasser 50 caractères")
    private String licenseNumber;

    @Size(max = 2000, message = "La bio ne peut pas dépasser 2000 caractères")
    private String bio;

    @Min(value = 10, message = "La durée de consultation doit être d'au moins 10 minutes")
    @Max(value = 120, message = "La durée de consultation ne peut pas dépasser 120 minutes")
    @Builder.Default
    private Integer consultationDurationMinutes = 30;

    private UUID clinicId;

}
