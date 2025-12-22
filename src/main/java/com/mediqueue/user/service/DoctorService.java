package com.mediqueue.user.service;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mediqueue.clinic.entity.Clinic;
import com.mediqueue.clinic.repository.ClinicRepository;
import com.mediqueue.common.dto.PageResponse;
import com.mediqueue.common.exception.DuplicateResourceException;
import com.mediqueue.common.exception.ErrorCode;
import com.mediqueue.common.exception.ResourceNotFoundException;
import com.mediqueue.security.entity.User;
import com.mediqueue.user.dto.CreateDoctorRequest;
import com.mediqueue.user.dto.DoctorDto;
import com.mediqueue.user.dto.UpdateDoctorRequest;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.mapper.DoctorMapper;
import com.mediqueue.user.repository.DoctorRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final ClinicRepository clinicRepository;
    private final DoctorMapper doctorMapper;

    @Transactional
    public DoctorDto createDoctor(CreateDoctorRequest request) {
        User currentUser = getCurrentUser();

        if (doctorRepository.existsByUserId(currentUser.getId())) {
            throw new DuplicateResourceException(ErrorCode.DOCTOR_PROFILE_EXISTS);
        }

        if (doctorRepository.existsByLicenseNumber(request.getLicenseNumber())) {
            throw new DuplicateResourceException(ErrorCode.DOCTOR_LICENSE_EXISTS);
        }

        Doctor doctor = doctorMapper.toEntity(request);
        doctor.setUser(currentUser);

        if (request.getClinicId() != null) {
            Clinic clinic = clinicRepository.findById(request.getClinicId())
                    .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.CLINIC_NOT_FOUND));
            doctor.setClinic(clinic);
        }

        doctor = doctorRepository.save(doctor);
        log.info("Doctor profile created for user: {}", currentUser.getEmail());

        return doctorMapper.toDto(doctor);
    }

    @Transactional(readOnly = true)
    public DoctorDto getDoctorById(UUID id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.DOCTOR_NOT_FOUND));
        return doctorMapper.toDto(doctor);
    }

    @Transactional(readOnly = true)
    public DoctorDto getCurrentDoctorProfile() {
        User currentUser = getCurrentUser();
        Doctor doctor = doctorRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.DOCTOR_NOT_FOUND));
        return doctorMapper.toDto(doctor);
    }

    @Transactional(readOnly = true)
    public PageResponse<DoctorDto> getAllDoctors(Pageable pageable) {
        Page<DoctorDto> page = doctorRepository.findAll(pageable)
                .map(doctorMapper::toDto);
        return PageResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PageResponse<DoctorDto> searchDoctors(String search, Pageable pageable) {
        Page<DoctorDto> page = doctorRepository.searchDoctors(search, pageable)
                .map(doctorMapper::toDto);
        return PageResponse.of(page);
    }

    @Transactional(readOnly = true)
    public List<DoctorDto> getDoctorsByClinic(UUID clinicId) {
        return doctorRepository.findByClinicId(clinicId).stream()
                .map(doctorMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DoctorDto> getDoctorsBySpeciality(String speciality) {
        return doctorRepository.findBySpeciality(speciality).stream()
                .map(doctorMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> getAllSpecialities() {
        return doctorRepository.findAllSpecialities();
    }

    @Transactional
    public DoctorDto updateDoctor(UUID id, UpdateDoctorRequest request) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.DOCTOR_NOT_FOUND));

        doctorMapper.updateEntity(request, doctor);

        if (request.getClinicId() != null) {
            Clinic clinic = clinicRepository.findById(request.getClinicId())
                    .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.CLINIC_NOT_FOUND));
            doctor.setClinic(clinic);
        }

        doctor = doctorRepository.save(doctor);
        log.info("Doctor profile updated: {}", id);

        return doctorMapper.toDto(doctor);
    }

    @Transactional
    public DoctorDto updateCurrentDoctorProfile(UpdateDoctorRequest request) {
        User currentUser = getCurrentUser();
        Doctor doctor = doctorRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.DOCTOR_NOT_FOUND));

        doctorMapper.updateEntity(request, doctor);

        if (request.getClinicId() != null) {
            Clinic clinic = clinicRepository.findById(request.getClinicId())
                    .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.CLINIC_NOT_FOUND));
            doctor.setClinic(clinic);
        }

        doctor = doctorRepository.save(doctor);
        log.info("Doctor profile updated for user: {}", currentUser.getEmail());

        return doctorMapper.toDto(doctor);
    }

    @Transactional
    public void deleteDoctor(UUID id) {
        if (!doctorRepository.existsById(id)) {
            throw new ResourceNotFoundException(ErrorCode.DOCTOR_NOT_FOUND);
        }
        doctorRepository.deleteById(id);
        log.info("Doctor deleted: {}", id);
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

}
