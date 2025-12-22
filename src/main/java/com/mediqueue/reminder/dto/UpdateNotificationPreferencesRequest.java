package com.mediqueue.reminder.dto;

import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;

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
public class UpdateNotificationPreferencesRequest {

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
