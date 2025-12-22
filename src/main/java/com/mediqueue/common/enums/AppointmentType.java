package com.mediqueue.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AppointmentType {

    FIRST_VISIT("Première consultation", 45),
    FOLLOW_UP("Consultation de suivi", 30),
    EMERGENCY("Urgence", 30),
    ROUTINE("Consultation de routine", 20);

    private final String displayName;
    private final int defaultDurationMinutes;

}
