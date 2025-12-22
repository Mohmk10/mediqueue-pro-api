package com.mediqueue.appointment.dto;

import com.mediqueue.common.enums.AppointmentStatus;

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
public class ChangeStatusRequest {

    @NotNull(message = "Le nouveau statut est obligatoire")
    private AppointmentStatus status;

    @Size(max = 500, message = "La raison ne peut pas dépasser 500 caractères")
    private String reason;

}
