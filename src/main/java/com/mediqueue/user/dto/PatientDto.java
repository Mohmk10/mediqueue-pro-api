package com.mediqueue.user.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mediqueue.common.enums.Gender;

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
public class PatientDto {

    private UUID id;
    private UUID userId;
    private String email;
    private String phone;
    private String firstName;
    private String lastName;
    private String fullName;
    private LocalDate birthDate;
    private Gender gender;
    private String address;
    private String city;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String bloodType;
    private String allergies;
    private String medicalNotes;
    private String photoUrl;
    private LocalDateTime createdAt;

}
