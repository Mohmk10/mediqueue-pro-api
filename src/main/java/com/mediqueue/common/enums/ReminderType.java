package com.mediqueue.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReminderType {

    CONFIRMATION("Confirmation de rendez-vous"),
    REMINDER_48H("Rappel 48h avant"),
    REMINDER_24H("Rappel 24h avant"),
    REMINDER_2H("Rappel 2h avant"),
    QUEUE_TURN("C'est votre tour");

    private final String displayName;

}
