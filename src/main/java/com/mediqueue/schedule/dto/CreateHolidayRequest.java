package com.mediqueue.schedule.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.Future;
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
public class CreateHolidayRequest {

    @NotNull(message = "La date est obligatoire")
    @Future(message = "La date doit être dans le futur")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    @Size(max = 200, message = "La raison ne peut pas dépasser 200 caractères")
    private String reason;

    @Builder.Default
    private Boolean isFullDay = true;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime startTime;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime endTime;

}
