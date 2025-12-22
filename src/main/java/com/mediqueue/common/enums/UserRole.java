package com.mediqueue.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum UserRole {

    PATIENT("Patient", "ROLE_PATIENT"),
    DOCTOR("Médecin", "ROLE_DOCTOR"),
    SECRETARY("Secrétaire", "ROLE_SECRETARY"),
    ADMIN("Administrateur", "ROLE_ADMIN");

    private final String displayName;
    private final String authority;

}
