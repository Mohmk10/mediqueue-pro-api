package com.mediqueue.preconsultation.dto;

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
public class SubmitPreconsultationRequest {

    private UUID templateId;

    private String responses;

    @Size(max = 2000, message = "Les symptômes ne peuvent pas dépasser 2000 caractères")
    private String symptoms;

    @Size(max = 100, message = "La durée des symptômes ne peut pas dépasser 100 caractères")
    private String symptomDuration;

    @Min(value = 0, message = "Le niveau de douleur doit être entre 0 et 10")
    @Max(value = 10, message = "Le niveau de douleur doit être entre 0 et 10")
    private Integer painLevel;

    @Size(max = 2000, message = "Les médicaments ne peuvent pas dépasser 2000 caractères")
    private String currentMedications;

    @Size(max = 1000, message = "Les allergies ne peuvent pas dépasser 1000 caractères")
    private String allergies;

    @Size(max = 2000, message = "Les antécédents médicaux ne peuvent pas dépasser 2000 caractères")
    private String medicalHistory;

    private String documents;

}
