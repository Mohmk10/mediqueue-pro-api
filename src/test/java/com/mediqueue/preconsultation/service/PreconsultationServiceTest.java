package com.mediqueue.preconsultation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.mediqueue.appointment.entity.Appointment;
import com.mediqueue.appointment.repository.AppointmentRepository;
import com.mediqueue.common.enums.AppointmentStatus;
import com.mediqueue.common.enums.UserRole;
import com.mediqueue.common.exception.BusinessException;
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
import com.mediqueue.user.entity.Patient;
import com.mediqueue.user.repository.DoctorRepository;

@ExtendWith(MockitoExtension.class)
class PreconsultationServiceTest {

    @Mock
    private FormTemplateRepository templateRepository;

    @Mock
    private PreconsultationFormRepository formRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private PreconsultationMapper mapper;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private PreconsultationService preconsultationService;

    private User testUser;
    private Doctor testDoctor;
    private Patient testPatient;
    private Appointment testAppointment;
    private FormTemplate testTemplate;
    private FormTemplateDto testTemplateDto;
    private PreconsultationForm testForm;
    private PreconsultationFormDto testFormDto;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("doctor@test.com")
                .role(UserRole.DOCTOR)
                .build();

        testDoctor = Doctor.builder()
                .id(UUID.randomUUID())
                .user(testUser)
                .firstName("Dr")
                .lastName("Martin")
                .speciality("Généraliste")
                .build();

        testPatient = Patient.builder()
                .id(UUID.randomUUID())
                .firstName("Jean")
                .lastName("Dupont")
                .build();

        testAppointment = Appointment.builder()
                .id(UUID.randomUUID())
                .patient(testPatient)
                .doctor(testDoctor)
                .scheduledAt(LocalDateTime.now().plusDays(1))
                .status(AppointmentStatus.SCHEDULED)
                .build();

        testTemplate = FormTemplate.builder()
                .id(UUID.randomUUID())
                .doctor(testDoctor)
                .name("Formulaire général")
                .speciality("Généraliste")
                .isActive(true)
                .build();

        testTemplateDto = FormTemplateDto.builder()
                .id(testTemplate.getId())
                .name("Formulaire général")
                .speciality("Généraliste")
                .build();

        testForm = PreconsultationForm.builder()
                .id(UUID.randomUUID())
                .appointment(testAppointment)
                .template(testTemplate)
                .symptoms("Maux de tête")
                .painLevel(5)
                .build();

        testFormDto = PreconsultationFormDto.builder()
                .id(testForm.getId())
                .appointmentId(testAppointment.getId())
                .symptoms("Maux de tête")
                .painLevel(5)
                .build();
    }

    private void setupSecurityContext() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUser);
        SecurityContextHolder.setContext(securityContext);
    }

    @Nested
    @DisplayName("createTemplate")
    class CreateTemplateTests {

        @Test
        @DisplayName("should create template successfully")
        void shouldCreateTemplateSuccessfully() {
            setupSecurityContext();

            CreateFormTemplateRequest request = CreateFormTemplateRequest.builder()
                    .name("Formulaire général")
                    .build();

            when(doctorRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testDoctor));
            when(mapper.toEntity(request)).thenReturn(testTemplate);
            when(templateRepository.save(any(FormTemplate.class))).thenReturn(testTemplate);
            when(mapper.toDto(testTemplate)).thenReturn(testTemplateDto);

            FormTemplateDto result = preconsultationService.createTemplate(request);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Formulaire général");
            verify(templateRepository).save(any(FormTemplate.class));
        }

        @Test
        @DisplayName("should use doctor speciality if not provided")
        void shouldUseDoctorSpecialityIfNotProvided() {
            setupSecurityContext();

            testTemplate.setSpeciality(null);
            
            CreateFormTemplateRequest request = CreateFormTemplateRequest.builder()
                    .name("Formulaire général")
                    .build();

            when(doctorRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testDoctor));
            when(mapper.toEntity(request)).thenReturn(testTemplate);
            when(templateRepository.save(any(FormTemplate.class))).thenReturn(testTemplate);
            when(mapper.toDto(testTemplate)).thenReturn(testTemplateDto);

            preconsultationService.createTemplate(request);

            verify(templateRepository).save(any(FormTemplate.class));
        }
    }

    @Nested
    @DisplayName("getMyTemplates")
    class GetMyTemplatesTests {

        @Test
        @DisplayName("should return doctor templates")
        void shouldReturnDoctorTemplates() {
            setupSecurityContext();

            when(doctorRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testDoctor));
            when(templateRepository.findByDoctorIdAndIsActiveTrue(testDoctor.getId()))
                    .thenReturn(List.of(testTemplate));
            when(mapper.toDto(testTemplate)).thenReturn(testTemplateDto);

            List<FormTemplateDto> result = preconsultationService.getMyTemplates();

            assertThat(result).hasSize(1);
        }
    }

    @Nested
    @DisplayName("getTemplatesForAppointment")
    class GetTemplatesForAppointmentTests {

        @Test
        @DisplayName("should return templates for appointment")
        void shouldReturnTemplatesForAppointment() {
            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));
            when(templateRepository.findAvailableTemplates(testDoctor.getId(), testDoctor.getSpeciality()))
                    .thenReturn(List.of(testTemplate));
            when(mapper.toDto(testTemplate)).thenReturn(testTemplateDto);

            List<FormTemplateDto> result = preconsultationService.getTemplatesForAppointment(
                    testAppointment.getId());

            assertThat(result).hasSize(1);
        }

        @Test
        @DisplayName("should throw exception when appointment not found")
        void shouldThrowExceptionWhenAppointmentNotFound() {
            UUID unknownId = UUID.randomUUID();
            when(appointmentRepository.findById(unknownId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> preconsultationService.getTemplatesForAppointment(unknownId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getTemplateById")
    class GetTemplateByIdTests {

        @Test
        @DisplayName("should return template when found")
        void shouldReturnTemplateWhenFound() {
            when(templateRepository.findById(testTemplate.getId()))
                    .thenReturn(Optional.of(testTemplate));
            when(mapper.toDto(testTemplate)).thenReturn(testTemplateDto);

            FormTemplateDto result = preconsultationService.getTemplateById(testTemplate.getId());

            assertThat(result).isNotNull();
        }

        @Test
        @DisplayName("should throw exception when not found")
        void shouldThrowExceptionWhenNotFound() {
            UUID unknownId = UUID.randomUUID();
            when(templateRepository.findById(unknownId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> preconsultationService.getTemplateById(unknownId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("deleteTemplate")
    class DeleteTemplateTests {

        @Test
        @DisplayName("should deactivate template")
        void shouldDeactivateTemplate() {
            when(templateRepository.findById(testTemplate.getId()))
                    .thenReturn(Optional.of(testTemplate));

            preconsultationService.deleteTemplate(testTemplate.getId());

            verify(templateRepository).save(testTemplate);
            assertThat(testTemplate.getIsActive()).isFalse();
        }

        @Test
        @DisplayName("should throw exception when not found")
        void shouldThrowExceptionWhenNotFound() {
            UUID unknownId = UUID.randomUUID();
            when(templateRepository.findById(unknownId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> preconsultationService.deleteTemplate(unknownId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("createOrUpdateForm")
    class CreateOrUpdateFormTests {

        @Test
        @DisplayName("should create new form")
        void shouldCreateNewForm() {
            SubmitPreconsultationRequest request = SubmitPreconsultationRequest.builder()
                    .symptoms("Maux de tête")
                    .painLevel(5)
                    .build();

            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));
            when(formRepository.findByAppointmentId(testAppointment.getId()))
                    .thenReturn(Optional.empty());
            when(formRepository.save(any(PreconsultationForm.class))).thenReturn(testForm);
            when(mapper.toDto(testForm)).thenReturn(testFormDto);

            PreconsultationFormDto result = preconsultationService.createOrUpdateForm(
                    testAppointment.getId(), request);

            assertThat(result).isNotNull();
            verify(formRepository).save(any(PreconsultationForm.class));
        }

        @Test
        @DisplayName("should update existing form")
        void shouldUpdateExistingForm() {
            SubmitPreconsultationRequest request = SubmitPreconsultationRequest.builder()
                    .symptoms("Maux de tête persistants")
                    .painLevel(7)
                    .build();

            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));
            when(formRepository.findByAppointmentId(testAppointment.getId()))
                    .thenReturn(Optional.of(testForm));
            when(formRepository.save(any(PreconsultationForm.class))).thenReturn(testForm);
            when(mapper.toDto(testForm)).thenReturn(testFormDto);

            PreconsultationFormDto result = preconsultationService.createOrUpdateForm(
                    testAppointment.getId(), request);

            assertThat(result).isNotNull();
            verify(mapper).updateFromRequest(request, testForm);
        }

        @Test
        @DisplayName("should throw exception when already submitted")
        void shouldThrowExceptionWhenAlreadySubmitted() {
            testForm.setSubmittedAt(LocalDateTime.now());

            SubmitPreconsultationRequest request = SubmitPreconsultationRequest.builder()
                    .symptoms("Maux de tête")
                    .build();

            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));
            when(formRepository.findByAppointmentId(testAppointment.getId()))
                    .thenReturn(Optional.of(testForm));

            assertThatThrownBy(() -> preconsultationService.createOrUpdateForm(
                    testAppointment.getId(), request))
                    .isInstanceOf(BusinessException.class);
        }

        @Test
        @DisplayName("should set template when provided")
        void shouldSetTemplateWhenProvided() {
            SubmitPreconsultationRequest request = SubmitPreconsultationRequest.builder()
                    .templateId(testTemplate.getId())
                    .symptoms("Maux de tête")
                    .build();

            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));
            when(formRepository.findByAppointmentId(testAppointment.getId()))
                    .thenReturn(Optional.empty());
            when(templateRepository.findById(testTemplate.getId()))
                    .thenReturn(Optional.of(testTemplate));
            when(formRepository.save(any(PreconsultationForm.class))).thenReturn(testForm);
            when(mapper.toDto(testForm)).thenReturn(testFormDto);

            preconsultationService.createOrUpdateForm(testAppointment.getId(), request);

            verify(templateRepository).findById(testTemplate.getId());
        }
    }

    @Nested
    @DisplayName("submitForm")
    class SubmitFormTests {

        @Test
        @DisplayName("should submit form successfully")
        void shouldSubmitFormSuccessfully() {
            when(formRepository.findByAppointmentId(testAppointment.getId()))
                    .thenReturn(Optional.of(testForm));
            when(formRepository.save(any(PreconsultationForm.class))).thenReturn(testForm);
            when(mapper.toDto(testForm)).thenReturn(testFormDto);

            PreconsultationFormDto result = preconsultationService.submitForm(testAppointment.getId());

            assertThat(result).isNotNull();
            verify(formRepository).save(testForm);
        }

        @Test
        @DisplayName("should throw exception when not found")
        void shouldThrowExceptionWhenNotFound() {
            when(formRepository.findByAppointmentId(testAppointment.getId()))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> preconsultationService.submitForm(testAppointment.getId()))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("should throw exception when already submitted")
        void shouldThrowExceptionWhenAlreadySubmitted() {
            testForm.setSubmittedAt(LocalDateTime.now());

            when(formRepository.findByAppointmentId(testAppointment.getId()))
                    .thenReturn(Optional.of(testForm));

            assertThatThrownBy(() -> preconsultationService.submitForm(testAppointment.getId()))
                    .isInstanceOf(BusinessException.class);
        }
    }

    @Nested
    @DisplayName("getFormByAppointment")
    class GetFormByAppointmentTests {

        @Test
        @DisplayName("should return form when found")
        void shouldReturnFormWhenFound() {
            when(formRepository.findByAppointmentId(testAppointment.getId()))
                    .thenReturn(Optional.of(testForm));
            when(mapper.toDto(testForm)).thenReturn(testFormDto);

            PreconsultationFormDto result = preconsultationService.getFormByAppointment(
                    testAppointment.getId());

            assertThat(result).isNotNull();
        }

        @Test
        @DisplayName("should throw exception when not found")
        void shouldThrowExceptionWhenNotFound() {
            when(formRepository.findByAppointmentId(testAppointment.getId()))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> preconsultationService.getFormByAppointment(testAppointment.getId()))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getPendingReviews")
    class GetPendingReviewsTests {

        @Test
        @DisplayName("should return pending reviews")
        void shouldReturnPendingReviews() {
            setupSecurityContext();

            when(doctorRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testDoctor));
            when(formRepository.findPendingReviewByDoctorId(testDoctor.getId()))
                    .thenReturn(List.of(testForm));
            when(mapper.toDto(testForm)).thenReturn(testFormDto);

            List<PreconsultationFormDto> result = preconsultationService.getPendingReviews();

            assertThat(result).hasSize(1);
        }
    }

    @Nested
    @DisplayName("markAsReviewed")
    class MarkAsReviewedTests {

        @Test
        @DisplayName("should mark form as reviewed")
        void shouldMarkFormAsReviewed() {
            setupSecurityContext();
            testForm.setSubmittedAt(LocalDateTime.now());

            when(doctorRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testDoctor));
            when(formRepository.findByAppointmentId(testAppointment.getId()))
                    .thenReturn(Optional.of(testForm));
            when(formRepository.save(any(PreconsultationForm.class))).thenReturn(testForm);
            when(mapper.toDto(testForm)).thenReturn(testFormDto);

            PreconsultationFormDto result = preconsultationService.markAsReviewed(testAppointment.getId());

            assertThat(result).isNotNull();
            verify(formRepository).save(testForm);
        }

        @Test
        @DisplayName("should throw exception when form not submitted")
        void shouldThrowExceptionWhenFormNotSubmitted() {
            setupSecurityContext();

            when(doctorRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testDoctor));
            when(formRepository.findByAppointmentId(testAppointment.getId()))
                    .thenReturn(Optional.of(testForm));

            assertThatThrownBy(() -> preconsultationService.markAsReviewed(testAppointment.getId()))
                    .isInstanceOf(BusinessException.class);
        }
    }

    @Nested
    @DisplayName("countPendingReviews")
    class CountPendingReviewsTests {

        @Test
        @DisplayName("should return count of pending reviews")
        void shouldReturnCountOfPendingReviews() {
            setupSecurityContext();

            when(doctorRepository.findByUserId(testUser.getId()))
                    .thenReturn(Optional.of(testDoctor));
            when(formRepository.countPendingReviewByDoctorId(testDoctor.getId()))
                    .thenReturn(3L);

            long result = preconsultationService.countPendingReviews();

            assertThat(result).isEqualTo(3L);
        }
    }

}
