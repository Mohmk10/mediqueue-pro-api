package com.mediqueue.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.mediqueue.common.dto.PageResponse;
import com.mediqueue.common.enums.Gender;
import com.mediqueue.common.enums.UserRole;
import com.mediqueue.common.exception.DuplicateResourceException;
import com.mediqueue.common.exception.ResourceNotFoundException;
import com.mediqueue.security.entity.User;
import com.mediqueue.security.repository.UserRepository;
import com.mediqueue.user.dto.CreatePatientRequest;
import com.mediqueue.user.dto.PatientDto;
import com.mediqueue.user.dto.UpdatePatientRequest;
import com.mediqueue.user.entity.Patient;
import com.mediqueue.user.mapper.PatientMapper;
import com.mediqueue.user.repository.PatientRepository;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PatientMapper patientMapper;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private PatientService patientService;

    private User testUser;
    private Patient testPatient;
    private PatientDto testPatientDto;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("patient@test.com")
                .role(UserRole.PATIENT)
                .build();

        testPatient = Patient.builder()
                .id(UUID.randomUUID())
                .user(testUser)
                .firstName("Jean")
                .lastName("Dupont")
                .birthDate(LocalDate.of(1990, 1, 15))
                .gender(Gender.MALE)
                .build();

        testPatientDto = PatientDto.builder()
                .id(testPatient.getId())
                .firstName("Jean")
                .lastName("Dupont")
                .email("patient@test.com")
                .build();
    }

    private void setupSecurityContext() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUser);
        SecurityContextHolder.setContext(securityContext);
    }

    @Nested
    @DisplayName("createPatient")
    class CreatePatientTests {

        @Test
        @DisplayName("should create patient successfully")
        void shouldCreatePatientSuccessfully() {
            setupSecurityContext();

            CreatePatientRequest request = CreatePatientRequest.builder()
                    .firstName("Jean")
                    .lastName("Dupont")
                    .birthDate(LocalDate.of(1990, 1, 15))
                    .gender(Gender.MALE)
                    .build();

            when(patientRepository.existsByUserId(testUser.getId())).thenReturn(false);
            when(patientMapper.toEntity(request)).thenReturn(testPatient);
            when(patientRepository.save(any(Patient.class))).thenReturn(testPatient);
            when(patientMapper.toDto(testPatient)).thenReturn(testPatientDto);

            PatientDto result = patientService.createPatient(request);

            assertThat(result).isNotNull();
            assertThat(result.getFirstName()).isEqualTo("Jean");
            verify(patientRepository).save(any(Patient.class));
        }

        @Test
        @DisplayName("should throw exception when profile already exists")
        void shouldThrowExceptionWhenProfileExists() {
            setupSecurityContext();

            CreatePatientRequest request = CreatePatientRequest.builder()
                    .firstName("Jean")
                    .lastName("Dupont")
                    .build();

            when(patientRepository.existsByUserId(testUser.getId())).thenReturn(true);

            assertThatThrownBy(() -> patientService.createPatient(request))
                    .isInstanceOf(DuplicateResourceException.class);
        }
    }

    @Nested
    @DisplayName("getPatientById")
    class GetPatientByIdTests {

        @Test
        @DisplayName("should return patient when found")
        void shouldReturnPatientWhenFound() {
            when(patientRepository.findById(testPatient.getId())).thenReturn(Optional.of(testPatient));
            when(patientMapper.toDto(testPatient)).thenReturn(testPatientDto);

            PatientDto result = patientService.getPatientById(testPatient.getId());

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(testPatient.getId());
        }

        @Test
        @DisplayName("should throw exception when not found")
        void shouldThrowExceptionWhenNotFound() {
            UUID unknownId = UUID.randomUUID();
            when(patientRepository.findById(unknownId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> patientService.getPatientById(unknownId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getCurrentPatientProfile")
    class GetCurrentPatientProfileTests {

        @Test
        @DisplayName("should return current patient profile")
        void shouldReturnCurrentPatientProfile() {
            setupSecurityContext();

            when(patientRepository.findByUserId(testUser.getId())).thenReturn(Optional.of(testPatient));
            when(patientMapper.toDto(testPatient)).thenReturn(testPatientDto);

            PatientDto result = patientService.getCurrentPatientProfile();

            assertThat(result).isNotNull();
            assertThat(result.getFirstName()).isEqualTo("Jean");
        }

        @Test
        @DisplayName("should throw exception when profile not found")
        void shouldThrowExceptionWhenProfileNotFound() {
            setupSecurityContext();

            when(patientRepository.findByUserId(testUser.getId())).thenReturn(Optional.empty());

            assertThatThrownBy(() -> patientService.getCurrentPatientProfile())
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getAllPatients")
    class GetAllPatientsTests {

        @Test
        @DisplayName("should return paginated patients")
        void shouldReturnPaginatedPatients() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Patient> patientPage = new PageImpl<>(List.of(testPatient), pageable, 1);

            when(patientRepository.findAll(pageable)).thenReturn(patientPage);
            when(patientMapper.toDto(testPatient)).thenReturn(testPatientDto);

            PageResponse<PatientDto> result = patientService.getAllPatients(pageable);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getTotalElements()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("searchPatients")
    class SearchPatientsTests {

        @Test
        @DisplayName("should search patients by term")
        void shouldSearchPatientsByTerm() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Patient> patientPage = new PageImpl<>(List.of(testPatient), pageable, 1);

            when(patientRepository.searchPatients("Jean", pageable)).thenReturn(patientPage);
            when(patientMapper.toDto(testPatient)).thenReturn(testPatientDto);

            PageResponse<PatientDto> result = patientService.searchPatients("Jean", pageable);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("updatePatient")
    class UpdatePatientTests {

        @Test
        @DisplayName("should update patient successfully")
        void shouldUpdatePatientSuccessfully() {
            UpdatePatientRequest request = UpdatePatientRequest.builder()
                    .firstName("Jean-Pierre")
                    .lastName("Dupont")
                    .build();

            when(patientRepository.findById(testPatient.getId())).thenReturn(Optional.of(testPatient));
            when(patientRepository.save(any(Patient.class))).thenReturn(testPatient);
            when(patientMapper.toDto(testPatient)).thenReturn(testPatientDto);

            PatientDto result = patientService.updatePatient(testPatient.getId(), request);

            assertThat(result).isNotNull();
            verify(patientMapper).updateEntity(request, testPatient);
            verify(patientRepository).save(testPatient);
        }

        @Test
        @DisplayName("should throw exception when patient not found")
        void shouldThrowExceptionWhenNotFound() {
            UUID unknownId = UUID.randomUUID();
            UpdatePatientRequest request = UpdatePatientRequest.builder().build();

            when(patientRepository.findById(unknownId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> patientService.updatePatient(unknownId, request))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("updateCurrentPatientProfile")
    class UpdateCurrentPatientProfileTests {

        @Test
        @DisplayName("should update current patient profile")
        void shouldUpdateCurrentPatientProfile() {
            setupSecurityContext();

            UpdatePatientRequest request = UpdatePatientRequest.builder()
                    .firstName("Jean-Pierre")
                    .build();

            when(patientRepository.findByUserId(testUser.getId())).thenReturn(Optional.of(testPatient));
            when(patientRepository.save(any(Patient.class))).thenReturn(testPatient);
            when(patientMapper.toDto(testPatient)).thenReturn(testPatientDto);

            PatientDto result = patientService.updateCurrentPatientProfile(request);

            assertThat(result).isNotNull();
            verify(patientMapper).updateEntity(request, testPatient);
        }
    }

    @Nested
    @DisplayName("deletePatient")
    class DeletePatientTests {

        @Test
        @DisplayName("should delete patient successfully")
        void shouldDeletePatientSuccessfully() {
            when(patientRepository.existsById(testPatient.getId())).thenReturn(true);

            patientService.deletePatient(testPatient.getId());

            verify(patientRepository).deleteById(testPatient.getId());
        }

        @Test
        @DisplayName("should throw exception when patient not found")
        void shouldThrowExceptionWhenNotFound() {
            UUID unknownId = UUID.randomUUID();
            when(patientRepository.existsById(unknownId)).thenReturn(false);

            assertThatThrownBy(() -> patientService.deletePatient(unknownId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

}
