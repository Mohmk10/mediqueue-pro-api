package com.mediqueue.waitlist.dto;

import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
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
public class CreateWaitlistRequest {

    @NotNull(message = "L'ID du médecin est obligatoire")
    private UUID doctorId;

    private String preferredDates;

    private String preferredTimes;

    @Min(value = 1, message = "Le niveau d'urgence doit être entre 1 et 5")
    @Max(value = 5, message = "Le niveau d'urgence doit être entre 1 et 5")
    @Builder.Default
    private Integer urgencyLevel = 1;

    @Size(max = 1000, message = "Les notes ne peuvent pas dépasser 1000 caractères")
    private String notes;

}
