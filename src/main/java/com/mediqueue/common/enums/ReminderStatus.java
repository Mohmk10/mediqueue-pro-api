package com.mediqueue.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReminderStatus {

    PENDING("En attente"),
    SENT("Envoyé"),
    DELIVERED("Délivré"),
    FAILED("Échec");

    private final String displayName;

}
