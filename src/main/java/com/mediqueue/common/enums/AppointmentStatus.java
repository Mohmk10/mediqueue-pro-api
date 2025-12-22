package com.mediqueue.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AppointmentStatus {

    SCHEDULED("Planifié", false),
    CONFIRMED("Confirmé", false),
    CHECKED_IN("Arrivé", false),
    IN_QUEUE("En attente", false),
    IN_PROGRESS("En cours", false),
    COMPLETED("Terminé", true),
    NO_SHOW("Absent", true),
    CANCELLED("Annulé", true);

    private final String displayName;
    private final boolean terminal;

    public boolean canTransitionTo(AppointmentStatus newStatus) {
        if (this.terminal) {
            return false;
        }

        return switch (this) {
            case SCHEDULED -> newStatus == CONFIRMED || newStatus == CANCELLED;
            case CONFIRMED -> newStatus == CHECKED_IN || newStatus == CANCELLED || newStatus == NO_SHOW;
            case CHECKED_IN -> newStatus == IN_QUEUE || newStatus == CANCELLED;
            case IN_QUEUE -> newStatus == IN_PROGRESS || newStatus == NO_SHOW;
            case IN_PROGRESS -> newStatus == COMPLETED;
            default -> false;
        };
    }

}
