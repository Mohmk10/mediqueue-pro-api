package com.mediqueue.reminder.dto;

import java.time.LocalTime;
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
public class NotificationPreferencesDto {

    private UUID id;
    private UUID userId;

    private Boolean emailEnabled;
    private Boolean smsEnabled;
    private Boolean pushEnabled;
    private Boolean whatsappEnabled;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime quietHoursStart;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime quietHoursEnd;

    private Boolean reminder48h;
    private Boolean reminder24h;
    private Boolean reminder2h;

}
