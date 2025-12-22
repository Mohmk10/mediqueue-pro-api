package com.mediqueue.preconsultation.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonRawValue;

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
public class PreconsultationFormDto {

    private UUID id;
    private UUID appointmentId;
    private UUID templateId;
    private String templateName;

    @JsonRawValue
    private String responses;

    private String symptoms;
    private String symptomDuration;
    private Integer painLevel;
    private String currentMedications;
    private String allergies;
    private String medicalHistory;

    @JsonRawValue
    private String documents;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime submittedAt;

    private UUID reviewedById;
    private String reviewedByName;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime reviewedAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    private Boolean isSubmitted;
    private Boolean isReviewed;

}
