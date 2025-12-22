package com.mediqueue.preconsultation.dto;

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
public class CreateFormTemplateRequest {

    @Size(max = 100, message = "La spécialité ne peut pas dépasser 100 caractères")
    private String speciality;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 200, message = "Le nom ne peut pas dépasser 200 caractères")
    private String name;

    private String description;

    private String questions;

    @Builder.Default
    private Boolean isDefault = false;

}
