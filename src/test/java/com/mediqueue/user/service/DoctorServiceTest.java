package com.mediqueue.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

import com.mediqueue.clinic.entity.Clinic;
import com.mediqueue.clinic.repository.ClinicRepository;
import com.mediqueue.common.dto.PageResponse;
import com.mediqueue.common.enums.UserRole;
import com.mediqueue.common.exception.DuplicateResourceException;
import com.mediqueue.common.exception.ResourceNotFoundException;
import com.mediqueue.security.entity.User;
import com.mediqueue.user.dto.CreateDoctorRequest;
import com.mediqueue.user.dto.DoctorDto;
import com.mediqueue.user.dto.UpdateDoctorRequest;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.mapper.DoctorMapper;
import com.mediqueue.user.repository.DoctorRepository;

@ExtendWith(MockitoExtension.class)
class DoctorServiceTest {

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private ClinicRepository clinicRepository;

    @Mock
    private DoctorMapper doctorMapper;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private DoctorService doctorService;

    private User testUser;
    private Doctor testDoctor;
    private DoctorDto testDoctorDto;
    private Clinic testClinic;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("doctor@test.com")
                .role(UserRole.DOCTOR)
                .build();

        testClinic = Clinic.builder()
                .id(UUID.randomUUID())
                .name("Clinique Test")
                .city("Paris")
                .build();

        testDoctor = Doctor.builder()
                .id(UUID.randomUUID())
                .user(testUser)
                .firstName("Dr")
                .lastName("Martin")
                .speciality("Généraliste")
                .licenseNumber("DOC123456")
                .consultationDurationMinutes(30)
                .clinic(testClinic)
                .build();

        testDoctorDto = DoctorDto.builder()
                .id(testDoctor.getId())
                .firstName("Dr")
                .lastName("Martin")
                .speciality("Généraliste")
                .licenseNumber("DOC123456")
                .build();
    }

    private void setupSecurityContext() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUser);
        SecurityContextHolder.setContext(securityContext);
    }

    @Nested
    @DisplayName("createDoctor")
    class CreateDoctorTests {

        @Test
        @DisplayName("should create doctor successfully")
        void shouldCreateDoctorSuccessfully() {
            setupSecurityContext();

            CreateDoctorRequest request = CreateDoctorRequest.builder()
                    .firstName("Dr")
                    .lastName("Martin")
                    .speciality("Généraliste")
                    .licenseNumber("DOC123456")
                    .build();

            when(doctorRepository.existsByUserId(testUser.getId())).thenReturn(false);
            when(doctorRepository.existsByLicenseNumber(request.getLicenseNumber())).thenReturn(false);
            when(doctorMapper.toEntity(request)).thenReturn(testDoctor);
            when(doctorRepository.save(any(Doctor.class))).thenReturn(testDoctor);
            when(doctorMapper.toDto(testDoctor)).thenReturn(testDoctorDto);

            DoctorDto result = doctorService.createDoctor(request);

            assertThat(result).isNotNull();
            assertThat(result.getSpeciality()).isEqualTo("Généraliste");
            verify(doctorRepository).save(any(Doctor.class));
        }

        @Test
        @DisplayName("should create doctor with clinic")
        void shouldCreateDoctorWithClinic() {
            setupSecurityContext();

            CreateDoctorRequest request = CreateDoctorRequest.builder()
                    .firstName("Dr")
                    .lastName("Martin")
                    .speciality("Généraliste")
                    .licenseNumber("DOC123456")
                    .clinicId(testClinic.getId())
                    .build();

            when(doctorRepository.existsByUserId(testUser.getId())).thenReturn(false);
            when(doctorRepository.existsByLicenseNumber(request.getLicenseNumber())).thenReturn(false);
            when(doctorMapper.toEntity(request)).thenReturn(testDoctor);
            when(clinicRepository.findById(testClinic.getId())).thenReturn(Optional.of(testClinic));
            when(doctorRepository.save(any(Doctor.class))).thenReturn(testDoctor);
            when(doctorMapper.toDto(testDoctor)).thenReturn(testDoctorDto);

            DoctorDto result = doctorService.createDoctor(request);

            assertThat(result).isNotNull();
            verify(clinicRepository).findById(testClinic.getId());
        }

        @Test
        @DisplayName("should throw exception when profile already exists")
        void shouldThrowExceptionWhenProfileExists() {
            setupSecurityContext();

            CreateDoctorRequest request = CreateDoctorRequest.builder()
                    .firstName("Dr")
                    .lastName("Martin")
                    .licenseNumber("DOC123456")
                    .build();

            when(doctorRepository.existsByUserId(testUser.getId())).thenReturn(true);

            assertThatThrownBy(() -> doctorService.createDoctor(request))
                    .isInstanceOf(DuplicateResourceException.class);
        }

        @Test
        @DisplayName("should throw exception when license number already exists")
        void shouldThrowExceptionWhenLicenseExists() {
            setupSecurityContext();

            CreateDoctorRequest request = CreateDoctorRequest.builder()
                    .firstName("Dr")
                    .lastName("Martin")
                    .licenseNumber("DOC123456")
                    .build();

            when(doctorRepository.existsByUserId(testUser.getId())).thenReturn(false);
            when(doctorRepository.existsByLicenseNumber(request.getLicenseNumber())).thenReturn(true);

            assertThatThrownBy(() -> doctorService.createDoctor(request))
                    .isInstanceOf(DuplicateResourceException.class);
        }
    }

    @Nested
    @DisplayName("getDoctorById")
    class GetDoctorByIdTests {

        @Test
        @DisplayName("should return doctor when found")
        void shouldReturnDoctorWhenFound() {
            when(doctorRepository.findById(testDoctor.getId())).thenReturn(Optional.of(testDoctor));
            when(doctorMapper.toDto(testDoctor)).thenReturn(testDoctorDto);

            DoctorDto result = doctorService.getDoctorById(testDoctor.getId());

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(testDoctor.getId());
        }

        @Test
        @DisplayName("should throw exception when not found")
        void shouldThrowExceptionWhenNotFound() {
            UUID unknownId = UUID.randomUUID();
            when(doctorRepository.findById(unknownId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> doctorService.getDoctorById(unknownId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getCurrentDoctorProfile")
    class GetCurrentDoctorProfileTests {

        @Test
        @DisplayName("should return current doctor profile")
        void shouldReturnCurrentDoctorProfile() {
            setupSecurityContext();

            when(doctorRepository.findByUserId(testUser.getId())).thenReturn(Optional.of(testDoctor));
            when(doctorMapper.toDto(testDoctor)).thenReturn(testDoctorDto);

            DoctorDto result = doctorService.getCurrentDoctorProfile();

            assertThat(result).isNotNull();
            assertThat(result.getFirstName()).isEqualTo("Dr");
        }

        @Test
        @DisplayName("should throw exception when profile not found")
        void shouldThrowExceptionWhenProfileNotFound() {
            setupSecurityContext();

            when(doctorRepository.findByUserId(testUser.getId())).thenReturn(Optional.empty());

            assertThatThrownBy(() -> doctorService.getCurrentDoctorProfile())
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getAllDoctors")
    class GetAllDoctorsTests {

        @Test
        @DisplayName("should return paginated doctors")
        void shouldReturnPaginatedDoctors() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Doctor> doctorPage = new PageImpl<>(List.of(testDoctor), pageable, 1);

            when(doctorRepository.findAll(pageable)).thenReturn(doctorPage);
            when(doctorMapper.toDto(testDoctor)).thenReturn(testDoctorDto);

            PageResponse<DoctorDto> result = doctorService.getAllDoctors(pageable);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("searchDoctors")
    class SearchDoctorsTests {

        @Test
        @DisplayName("should search doctors by term")
        void shouldSearchDoctorsByTerm() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Doctor> doctorPage = new PageImpl<>(List.of(testDoctor), pageable, 1);

            when(doctorRepository.searchDoctors("Martin", pageable)).thenReturn(doctorPage);
            when(doctorMapper.toDto(testDoctor)).thenReturn(testDoctorDto);

            PageResponse<DoctorDto> result = doctorService.searchDoctors("Martin", pageable);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("getDoctorsByClinic")
    class GetDoctorsByClinicTests {

        @Test
        @DisplayName("should return doctors by clinic")
        void shouldReturnDoctorsByClinic() {
            when(doctorRepository.findByClinicId(testClinic.getId())).thenReturn(List.of(testDoctor));
            when(doctorMapper.toDto(testDoctor)).thenReturn(testDoctorDto);

            List<DoctorDto> result = doctorService.getDoctorsByClinic(testClinic.getId());

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getLastName()).isEqualTo("Martin");
        }
    }

    @Nested
    @DisplayName("getDoctorsBySpeciality")
    class GetDoctorsBySpecialityTests {

        @Test
        @DisplayName("should return doctors by speciality")
        void shouldReturnDoctorsBySpeciality() {
            when(doctorRepository.findBySpeciality("Généraliste")).thenReturn(List.of(testDoctor));
            when(doctorMapper.toDto(testDoctor)).thenReturn(testDoctorDto);

            List<DoctorDto> result = doctorService.getDoctorsBySpeciality("Généraliste");

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getSpeciality()).isEqualTo("Généraliste");
        }
    }

    @Nested
    @DisplayName("getAllSpecialities")
    class GetAllSpecialitiesTests {

        @Test
        @DisplayName("should return all specialities")
        void shouldReturnAllSpecialities() {
            List<String> specialities = List.of("Généraliste", "Cardiologue", "Dermatologue");
            when(doctorRepository.findAllSpecialities()).thenReturn(specialities);

            List<String> result = doctorService.getAllSpecialities();

            assertThat(result).hasSize(3);
            assertThat(result).contains("Généraliste", "Cardiologue");
        }
    }

    @Nested
    @DisplayName("updateDoctor")
    class UpdateDoctorTests {

        @Test
        @DisplayName("should update doctor successfully")
        void shouldUpdateDoctorSuccessfully() {
            UpdateDoctorRequest request = UpdateDoctorRequest.builder()
                    .firstName("Docteur")
                    .lastName("Martin")
                    .build();

            when(doctorRepository.findById(testDoctor.getId())).thenReturn(Optional.of(testDoctor));
            when(doctorRepository.save(any(Doctor.class))).thenReturn(testDoctor);
            when(doctorMapper.toDto(testDoctor)).thenReturn(testDoctorDto);

            DoctorDto result = doctorService.updateDoctor(testDoctor.getId(), request);

            assertThat(result).isNotNull();
            verify(doctorMapper).updateEntity(request, testDoctor);
        }

        @Test
        @DisplayName("should update doctor with new clinic")
        void shouldUpdateDoctorWithNewClinic() {
            Clinic newClinic = Clinic.builder()
                    .id(UUID.randomUUID())
                    .name("Nouvelle Clinique")
                    .build();

            UpdateDoctorRequest request = UpdateDoctorRequest.builder()
                    .clinicId(newClinic.getId())
                    .build();

            when(doctorRepository.findById(testDoctor.getId())).thenReturn(Optional.of(testDoctor));
            when(clinicRepository.findById(newClinic.getId())).thenReturn(Optional.of(newClinic));
            when(doctorRepository.save(any(Doctor.class))).thenReturn(testDoctor);
            when(doctorMapper.toDto(testDoctor)).thenReturn(testDoctorDto);

            doctorService.updateDoctor(testDoctor.getId(), request);

            verify(clinicRepository).findById(newClinic.getId());
        }

        @Test
        @DisplayName("should throw exception when doctor not found")
        void shouldThrowExceptionWhenNotFound() {
            UUID unknownId = UUID.randomUUID();
            UpdateDoctorRequest request = UpdateDoctorRequest.builder().build();

            when(doctorRepository.findById(unknownId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> doctorService.updateDoctor(unknownId, request))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("deleteDoctor")
    class DeleteDoctorTests {

        @Test
        @DisplayName("should delete doctor successfully")
        void shouldDeleteDoctorSuccessfully() {
            when(doctorRepository.existsById(testDoctor.getId())).thenReturn(true);

            doctorService.deleteDoctor(testDoctor.getId());

            verify(doctorRepository).deleteById(testDoctor.getId());
        }

        @Test
        @DisplayName("should throw exception when doctor not found")
        void shouldThrowExceptionWhenNotFound() {
            UUID unknownId = UUID.randomUUID();
            when(doctorRepository.existsById(unknownId)).thenReturn(false);

            assertThatThrownBy(() -> doctorService.deleteDoctor(unknownId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

}
