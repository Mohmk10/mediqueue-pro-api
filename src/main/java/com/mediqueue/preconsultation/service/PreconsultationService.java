package com.mediqueue.preconsultation.service;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mediqueue.appointment.entity.Appointment;
import com.mediqueue.appointment.repository.AppointmentRepository;
import com.mediqueue.common.exception.BusinessException;
import com.mediqueue.common.exception.ErrorCode;
import com.mediqueue.common.exception.ResourceNotFoundException;
import com.mediqueue.preconsultation.dto.CreateFormTemplateRequest;
import com.mediqueue.preconsultation.dto.FormTemplateDto;
import com.mediqueue.preconsultation.dto.PreconsultationFormDto;
import com.mediqueue.preconsultation.dto.SubmitPreconsultationRequest;
import com.mediqueue.preconsultation.entity.FormTemplate;
import com.mediqueue.preconsultation.entity.PreconsultationForm;
import com.mediqueue.preconsultation.mapper.PreconsultationMapper;
import com.mediqueue.preconsultation.repository.FormTemplateRepository;
import com.mediqueue.preconsultation.repository.PreconsultationFormRepository;
import com.mediqueue.security.entity.User;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.repository.DoctorRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PreconsultationService {

    private final FormTemplateRepository templateRepository;
    private final PreconsultationFormRepository formRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PreconsultationMapper mapper;

    @Transactional
    public FormTemplateDto createTemplate(CreateFormTemplateRequest request) {
        Doctor doctor = getCurrentDoctor();

        FormTemplate template = mapper.toEntity(request);
        template.setDoctor(doctor);
        if (template.getSpeciality() == null) {
            template.setSpeciality(doctor.getSpeciality());
        }

        template = templateRepository.save(template);
        log.info("Form template created: {} by doctor {}", template.getId(), doctor.getId());

        return mapper.toDto(template);
    }

    @Transactional(readOnly = true)
    public List<FormTemplateDto> getMyTemplates() {
        Doctor doctor = getCurrentDoctor();
        return templateRepository.findByDoctorIdAndIsActiveTrue(doctor.getId()).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FormTemplateDto> getTemplatesForAppointment(UUID appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.APPOINTMENT_NOT_FOUND));

        Doctor doctor = appointment.getDoctor();
        return templateRepository.findAvailableTemplates(doctor.getId(), doctor.getSpeciality()).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public FormTemplateDto getTemplateById(UUID id) {
        FormTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.FORM_TEMPLATE_NOT_FOUND));
        return mapper.toDto(template);
    }

    @Transactional
    public void deleteTemplate(UUID id) {
        FormTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.FORM_TEMPLATE_NOT_FOUND));
        template.setIsActive(false);
        templateRepository.save(template);
        log.info("Form template deactivated: {}", id);
    }

    @Transactional
    public PreconsultationFormDto createOrUpdateForm(UUID appointmentId, SubmitPreconsultationRequest request) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.APPOINTMENT_NOT_FOUND));

        PreconsultationForm form = formRepository.findByAppointmentId(appointmentId)
                .orElseGet(() -> PreconsultationForm.builder()
                        .appointment(appointment)
                        .build());

        if (form.isSubmitted()) {
            throw new BusinessException(ErrorCode.PRECONSULTATION_ALREADY_SUBMITTED);
        }

        if (request.getTemplateId() != null) {
            FormTemplate template = templateRepository.findById(request.getTemplateId())
                    .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.FORM_TEMPLATE_NOT_FOUND));
            form.setTemplate(template);
        }

        mapper.updateFromRequest(request, form);
        form = formRepository.save(form);

        log.info("Preconsultation form saved for appointment {}", appointmentId);
        return mapper.toDto(form);
    }

    @Transactional
    public PreconsultationFormDto submitForm(UUID appointmentId) {
        PreconsultationForm form = formRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PRECONSULTATION_NOT_FOUND));

        if (form.isSubmitted()) {
            throw new BusinessException(ErrorCode.PRECONSULTATION_ALREADY_SUBMITTED);
        }

        form.submit();
        form = formRepository.save(form);

        log.info("Preconsultation form submitted for appointment {}", appointmentId);
        return mapper.toDto(form);
    }

    @Transactional(readOnly = true)
    public PreconsultationFormDto getFormByAppointment(UUID appointmentId) {
        PreconsultationForm form = formRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PRECONSULTATION_NOT_FOUND));
        return mapper.toDto(form);
    }

    @Transactional(readOnly = true)
    public List<PreconsultationFormDto> getPendingReviews() {
        Doctor doctor = getCurrentDoctor();
        return formRepository.findPendingReviewByDoctorId(doctor.getId()).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Transactional
    public PreconsultationFormDto markAsReviewed(UUID appointmentId) {
        Doctor doctor = getCurrentDoctor();

        PreconsultationForm form = formRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PRECONSULTATION_NOT_FOUND));

        if (!form.isSubmitted()) {
            throw new BusinessException(ErrorCode.PRECONSULTATION_NOT_FOUND, 
                    "Le formulaire n'a pas encore été soumis");
        }

        form.markAsReviewed(doctor);
        form = formRepository.save(form);

        log.info("Preconsultation form reviewed for appointment {} by doctor {}", 
                appointmentId, doctor.getId());
        return mapper.toDto(form);
    }

    @Transactional(readOnly = true)
    public long countPendingReviews() {
        Doctor doctor = getCurrentDoctor();
        return formRepository.countPendingReviewByDoctorId(doctor.getId());
    }

    private Doctor getCurrentDoctor() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.DOCTOR_NOT_FOUND));
    }

}
