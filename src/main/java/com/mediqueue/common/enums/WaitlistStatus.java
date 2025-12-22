package com.mediqueue.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum WaitlistStatus {

    WAITING("En attente"),
    NOTIFIED("Notifié"),
    ASSIGNED("Assigné"),
    EXPIRED("Expiré"),
    CANCELLED("Annulé");

    private final String displayName;

}
