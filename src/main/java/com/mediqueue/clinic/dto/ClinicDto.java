package com.mediqueue.clinic.dto;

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
public class ClinicDto {

    private UUID id;
    private String name;
    private String address;
    private String city;
    private String phone;
    private String email;
    private String logoUrl;
    private String description;
    private Boolean isActive;
    private Integer doctorCount;
    private LocalDateTime createdAt;

}
