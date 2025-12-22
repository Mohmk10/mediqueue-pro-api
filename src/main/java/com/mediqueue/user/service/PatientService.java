package com.mediqueue.user.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mediqueue.common.dto.PageResponse;
import com.mediqueue.common.exception.DuplicateResourceException;
import com.mediqueue.common.exception.ErrorCode;
import com.mediqueue.common.exception.ResourceNotFoundException;
import com.mediqueue.security.entity.User;
import com.mediqueue.security.repository.UserRepository;
import com.mediqueue.user.dto.CreatePatientRequest;
import com.mediqueue.user.dto.PatientDto;
import com.mediqueue.user.dto.UpdatePatientRequest;
import com.mediqueue.user.entity.Patient;
import com.mediqueue.user.mapper.PatientMapper;
import com.mediqueue.user.repository.PatientRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final PatientMapper patientMapper;

    @Transactional
    public PatientDto createPatient(CreatePatientRequest request) {
        User currentUser = getCurrentUser();

        if (patientRepository.existsByUserId(currentUser.getId())) {
            throw new DuplicateResourceException(ErrorCode.PATIENT_PROFILE_EXISTS);
        }

        Patient patient = patientMapper.toEntity(request);
        patient.setUser(currentUser);

        patient = patientRepository.save(patient);
        log.info("Patient profile created for user: {}", currentUser.getEmail());

        return patientMapper.toDto(patient);
    }

    @Transactional(readOnly = true)
    public PatientDto getPatientById(UUID id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PATIENT_NOT_FOUND));
        return patientMapper.toDto(patient);
    }

    @Transactional(readOnly = true)
    public PatientDto getCurrentPatientProfile() {
        User currentUser = getCurrentUser();
        Patient patient = patientRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PATIENT_NOT_FOUND));
        return patientMapper.toDto(patient);
    }

    @Transactional(readOnly = true)
    public PageResponse<PatientDto> getAllPatients(Pageable pageable) {
        Page<PatientDto> page = patientRepository.findAll(pageable)
                .map(patientMapper::toDto);
        return PageResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PageResponse<PatientDto> searchPatients(String search, Pageable pageable) {
        Page<PatientDto> page = patientRepository.searchPatients(search, pageable)
                .map(patientMapper::toDto);
        return PageResponse.of(page);
    }

    @Transactional
    public PatientDto updatePatient(UUID id, UpdatePatientRequest request) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PATIENT_NOT_FOUND));

        patientMapper.updateEntity(request, patient);
        patient = patientRepository.save(patient);
        log.info("Patient profile updated: {}", id);

        return patientMapper.toDto(patient);
    }

    @Transactional
    public PatientDto updateCurrentPatientProfile(UpdatePatientRequest request) {
        User currentUser = getCurrentUser();
        Patient patient = patientRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PATIENT_NOT_FOUND));

        patientMapper.updateEntity(request, patient);
        patient = patientRepository.save(patient);
        log.info("Patient profile updated for user: {}", currentUser.getEmail());

        return patientMapper.toDto(patient);
    }

    @Transactional
    public void deletePatient(UUID id) {
        if (!patientRepository.existsById(id)) {
            throw new ResourceNotFoundException(ErrorCode.PATIENT_NOT_FOUND);
        }
        patientRepository.deleteById(id);
        log.info("Patient deleted: {}", id);
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

}
