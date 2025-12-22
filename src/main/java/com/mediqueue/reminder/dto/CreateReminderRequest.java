package com.mediqueue.reminder.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mediqueue.common.enums.ReminderChannel;
import com.mediqueue.common.enums.ReminderType;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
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
public class CreateReminderRequest {

    @NotNull(message = "L'ID du rendez-vous est obligatoire")
    private UUID appointmentId;

    @NotNull(message = "Le type de rappel est obligatoire")
    private ReminderType type;

    @NotNull(message = "Le canal est obligatoire")
    private ReminderChannel channel;

    @Future(message = "La date de programmation doit être dans le futur")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime scheduledAt;

}
