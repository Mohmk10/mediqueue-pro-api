package com.mediqueue.clinic.service;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mediqueue.clinic.dto.ClinicDto;
import com.mediqueue.clinic.dto.CreateClinicRequest;
import com.mediqueue.clinic.dto.UpdateClinicRequest;
import com.mediqueue.clinic.entity.Clinic;
import com.mediqueue.clinic.mapper.ClinicMapper;
import com.mediqueue.clinic.repository.ClinicRepository;
import com.mediqueue.common.dto.PageResponse;
import com.mediqueue.common.exception.ErrorCode;
import com.mediqueue.common.exception.ResourceNotFoundException;
import com.mediqueue.user.repository.DoctorRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClinicService {

    private final ClinicRepository clinicRepository;
    private final DoctorRepository doctorRepository;
    private final ClinicMapper clinicMapper;

    @Transactional
    public ClinicDto createClinic(CreateClinicRequest request) {
        Clinic clinic = clinicMapper.toEntity(request);
        clinic = clinicRepository.save(clinic);
        log.info("Clinic created: {}", clinic.getName());

        return clinicMapper.toDto(clinic);
    }

    @Transactional(readOnly = true)
    public ClinicDto getClinicById(UUID id) {
        Clinic clinic = clinicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.CLINIC_NOT_FOUND));

        ClinicDto dto = clinicMapper.toDto(clinic);
        dto.setDoctorCount(doctorRepository.findByClinicId(id).size());

        return dto;
    }

    @Transactional(readOnly = true)
    public PageResponse<ClinicDto> getAllClinics(Pageable pageable) {
        Page<ClinicDto> page = clinicRepository.findAll(pageable)
                .map(clinic -> {
                    ClinicDto dto = clinicMapper.toDto(clinic);
                    dto.setDoctorCount(doctorRepository.findByClinicId(clinic.getId()).size());
                    return dto;
                });
        return PageResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PageResponse<ClinicDto> searchClinics(String search, Pageable pageable) {
        Page<ClinicDto> page = clinicRepository.searchClinics(search, pageable)
                .map(clinic -> {
                    ClinicDto dto = clinicMapper.toDto(clinic);
                    dto.setDoctorCount(doctorRepository.findByClinicId(clinic.getId()).size());
                    return dto;
                });
        return PageResponse.of(page);
    }

    @Transactional(readOnly = true)
    public List<ClinicDto> getClinicsByCity(String city) {
        return clinicRepository.findByCity(city).stream()
                .map(clinic -> {
                    ClinicDto dto = clinicMapper.toDto(clinic);
                    dto.setDoctorCount(doctorRepository.findByClinicId(clinic.getId()).size());
                    return dto;
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> getAllCities() {
        return clinicRepository.findAllCities();
    }

    @Transactional
    public ClinicDto updateClinic(UUID id, UpdateClinicRequest request) {
        Clinic clinic = clinicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.CLINIC_NOT_FOUND));

        clinicMapper.updateEntity(request, clinic);
        clinic = clinicRepository.save(clinic);
        log.info("Clinic updated: {}", id);

        ClinicDto dto = clinicMapper.toDto(clinic);
        dto.setDoctorCount(doctorRepository.findByClinicId(id).size());

        return dto;
    }

    @Transactional
    public void deleteClinic(UUID id) {
        if (!clinicRepository.existsById(id)) {
            throw new ResourceNotFoundException(ErrorCode.CLINIC_NOT_FOUND);
        }
        clinicRepository.deleteById(id);
        log.info("Clinic deleted: {}", id);
    }

}
