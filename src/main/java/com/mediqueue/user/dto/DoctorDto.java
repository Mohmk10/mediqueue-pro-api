package com.mediqueue.user.dto;

import java.time.LocalDateTime;
import java.util.UUID;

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
public class DoctorDto {

    private UUID id;
    private UUID userId;
    private String email;
    private String phone;
    private String firstName;
    private String lastName;
    private String fullName;
    private String speciality;
    private String licenseNumber;
    private String bio;
    private String photoUrl;
    private Integer consultationDurationMinutes;
    private Boolean isAcceptingPatients;
    private ClinicSummary clinic;
    private LocalDateTime createdAt;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClinicSummary {
        private UUID id;
        private String name;
        private String city;
    }

}
