package com.mediqueue.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum QueueStatus {

    WAITING("En attente"),
    CALLED("Appelé"),
    IN_CONSULTATION("En consultation"),
    COMPLETED("Terminé"),
    SKIPPED("Passé");

    private final String displayName;

}
