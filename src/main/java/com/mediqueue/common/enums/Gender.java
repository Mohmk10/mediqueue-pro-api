package com.mediqueue.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Gender {

    MALE("Homme"),
    FEMALE("Femme"),
    OTHER("Autre");

    private final String displayName;

}
