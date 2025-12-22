package com.mediqueue.user.dto;

import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
public class UpdateDoctorRequest {

    @Size(min = 2, max = 100, message = "Le prénom doit contenir entre 2 et 100 caractères")
    private String firstName;

    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
    private String lastName;

    @Size(max = 100, message = "La spécialité ne peut pas dépasser 100 caractères")
    private String speciality;

    @Size(max = 2000, message = "La bio ne peut pas dépasser 2000 caractères")
    private String bio;

    private String photoUrl;

    @Min(value = 10, message = "La durée de consultation doit être d'au moins 10 minutes")
    @Max(value = 120, message = "La durée de consultation ne peut pas dépasser 120 minutes")
    private Integer consultationDurationMinutes;

    private Boolean isAcceptingPatients;

    private UUID clinicId;

}
