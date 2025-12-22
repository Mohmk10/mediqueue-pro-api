package com.mediqueue.queue.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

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
@JsonInclude(JsonInclude.Include.NON_NULL)
public class QueueEventDto {

    private EventType type;
    private UUID doctorId;
    private UUID queueEntryId;
    private UUID patientId;
    private String message;
    private QueueEntryDto entry;
    private QueueStateDto state;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    public enum EventType {
        PATIENT_CHECKED_IN,
        PATIENT_CALLED,
        PATIENT_SKIPPED,
        CONSULTATION_STARTED,
        CONSULTATION_COMPLETED,
        QUEUE_UPDATED,
        POSITION_CHANGED,
        YOUR_TURN
    }

    public static QueueEventDto patientCheckedIn(QueueEntryDto entry, QueueStateDto state) {
        return QueueEventDto.builder()
                .type(EventType.PATIENT_CHECKED_IN)
                .doctorId(entry.getDoctorId())
                .queueEntryId(entry.getId())
                .entry(entry)
                .state(state)
                .message("Nouveau patient dans la file")
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static QueueEventDto patientCalled(QueueEntryDto entry) {
        return QueueEventDto.builder()
                .type(EventType.PATIENT_CALLED)
                .doctorId(entry.getDoctorId())
                .queueEntryId(entry.getId())
                .patientId(entry.getPatient().getId())
                .entry(entry)
                .message("C'est votre tour!")
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static QueueEventDto yourTurn(QueueEntryDto entry) {
        return QueueEventDto.builder()
                .type(EventType.YOUR_TURN)
                .doctorId(entry.getDoctorId())
                .queueEntryId(entry.getId())
                .patientId(entry.getPatient().getId())
                .entry(entry)
                .message("Préparez-vous, c'est bientôt votre tour!")
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static QueueEventDto queueUpdated(UUID doctorId, QueueStateDto state) {
        return QueueEventDto.builder()
                .type(EventType.QUEUE_UPDATED)
                .doctorId(doctorId)
                .state(state)
                .message("File d'attente mise à jour")
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static QueueEventDto positionChanged(QueueEntryDto entry, int newPosition) {
        return QueueEventDto.builder()
                .type(EventType.POSITION_CHANGED)
                .doctorId(entry.getDoctorId())
                .queueEntryId(entry.getId())
                .patientId(entry.getPatient().getId())
                .entry(entry)
                .message(String.format("Nouvelle position: %d", newPosition))
                .timestamp(LocalDateTime.now())
                .build();
    }

}
