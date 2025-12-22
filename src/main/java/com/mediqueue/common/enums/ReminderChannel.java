package com.mediqueue.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReminderChannel {

    EMAIL("Email"),
    SMS("SMS"),
    PUSH("Notification push"),
    WHATSAPP("WhatsApp");

    private final String displayName;

}
