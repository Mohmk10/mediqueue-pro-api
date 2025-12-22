package com.mediqueue.clinic.service;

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

import com.mediqueue.clinic.dto.ClinicDto;
import com.mediqueue.clinic.dto.CreateClinicRequest;
import com.mediqueue.clinic.dto.UpdateClinicRequest;
import com.mediqueue.clinic.entity.Clinic;
import com.mediqueue.clinic.mapper.ClinicMapper;
import com.mediqueue.clinic.repository.ClinicRepository;
import com.mediqueue.common.dto.PageResponse;
import com.mediqueue.common.exception.ResourceNotFoundException;
import com.mediqueue.user.repository.DoctorRepository;

@ExtendWith(MockitoExtension.class)
class ClinicServiceTest {

    @Mock
    private ClinicRepository clinicRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private ClinicMapper clinicMapper;

    @InjectMocks
    private ClinicService clinicService;

    private Clinic testClinic;
    private ClinicDto testClinicDto;

    @BeforeEach
    void setUp() {
        testClinic = Clinic.builder()
                .id(UUID.randomUUID())
                .name("Clinique Santé Plus")
                .address("123 Rue de la Santé")
                .city("Paris")
                .phone("0123456789")
                .email("contact@clinique.fr")
                .isActive(true)
                .build();

        testClinicDto = ClinicDto.builder()
                .id(testClinic.getId())
                .name("Clinique Santé Plus")
                .address("123 Rue de la Santé")
                .city("Paris")
                .phone("0123456789")
                .email("contact@clinique.fr")
                .doctorCount(0)
                .build();
    }

    @Nested
    @DisplayName("createClinic")
    class CreateClinicTests {

        @Test
        @DisplayName("should create clinic successfully")
        void shouldCreateClinicSuccessfully() {
            CreateClinicRequest request = CreateClinicRequest.builder()
                    .name("Clinique Santé Plus")
                    .address("123 Rue de la Santé")
                    .city("Paris")
                    .phone("0123456789")
                    .build();

            when(clinicMapper.toEntity(request)).thenReturn(testClinic);
            when(clinicRepository.save(any(Clinic.class))).thenReturn(testClinic);
            when(clinicMapper.toDto(testClinic)).thenReturn(testClinicDto);

            ClinicDto result = clinicService.createClinic(request);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Clinique Santé Plus");
            verify(clinicRepository).save(any(Clinic.class));
        }
    }

    @Nested
    @DisplayName("getClinicById")
    class GetClinicByIdTests {

        @Test
        @DisplayName("should return clinic when found")
        void shouldReturnClinicWhenFound() {
            when(clinicRepository.findById(testClinic.getId())).thenReturn(Optional.of(testClinic));
            when(clinicMapper.toDto(testClinic)).thenReturn(testClinicDto);
            when(doctorRepository.findByClinicId(testClinic.getId())).thenReturn(List.of());

            ClinicDto result = clinicService.getClinicById(testClinic.getId());

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(testClinic.getId());
        }

        @Test
        @DisplayName("should include doctor count")
        void shouldIncludeDoctorCount() {
            testClinicDto.setDoctorCount(5);

            when(clinicRepository.findById(testClinic.getId())).thenReturn(Optional.of(testClinic));
            when(clinicMapper.toDto(testClinic)).thenReturn(testClinicDto);
            when(doctorRepository.findByClinicId(testClinic.getId())).thenReturn(List.of());

            ClinicDto result = clinicService.getClinicById(testClinic.getId());

            assertThat(result.getDoctorCount()).isEqualTo(0);
        }

        @Test
        @DisplayName("should throw exception when not found")
        void shouldThrowExceptionWhenNotFound() {
            UUID unknownId = UUID.randomUUID();
            when(clinicRepository.findById(unknownId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> clinicService.getClinicById(unknownId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getAllClinics")
    class GetAllClinicsTests {

        @Test
        @DisplayName("should return paginated clinics")
        void shouldReturnPaginatedClinics() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Clinic> clinicPage = new PageImpl<>(List.of(testClinic), pageable, 1);

            when(clinicRepository.findAll(pageable)).thenReturn(clinicPage);
            when(clinicMapper.toDto(testClinic)).thenReturn(testClinicDto);
            when(doctorRepository.findByClinicId(testClinic.getId())).thenReturn(List.of());

            PageResponse<ClinicDto> result = clinicService.getAllClinics(pageable);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getTotalElements()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("searchClinics")
    class SearchClinicsTests {

        @Test
        @DisplayName("should search clinics by term")
        void shouldSearchClinicsByTerm() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Clinic> clinicPage = new PageImpl<>(List.of(testClinic), pageable, 1);

            when(clinicRepository.searchClinics("Santé", pageable)).thenReturn(clinicPage);
            when(clinicMapper.toDto(testClinic)).thenReturn(testClinicDto);
            when(doctorRepository.findByClinicId(testClinic.getId())).thenReturn(List.of());

            PageResponse<ClinicDto> result = clinicService.searchClinics("Santé", pageable);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("getClinicsByCity")
    class GetClinicsByCityTests {

        @Test
        @DisplayName("should return clinics by city")
        void shouldReturnClinicsByCity() {
            when(clinicRepository.findByCity("Paris")).thenReturn(List.of(testClinic));
            when(clinicMapper.toDto(testClinic)).thenReturn(testClinicDto);
            when(doctorRepository.findByClinicId(testClinic.getId())).thenReturn(List.of());

            List<ClinicDto> result = clinicService.getClinicsByCity("Paris");

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getCity()).isEqualTo("Paris");
        }
    }

    @Nested
    @DisplayName("getAllCities")
    class GetAllCitiesTests {

        @Test
        @DisplayName("should return all cities")
        void shouldReturnAllCities() {
            List<String> cities = List.of("Paris", "Lyon", "Marseille");
            when(clinicRepository.findAllCities()).thenReturn(cities);

            List<String> result = clinicService.getAllCities();

            assertThat(result).hasSize(3);
            assertThat(result).contains("Paris", "Lyon", "Marseille");
        }
    }

    @Nested
    @DisplayName("updateClinic")
    class UpdateClinicTests {

        @Test
        @DisplayName("should update clinic successfully")
        void shouldUpdateClinicSuccessfully() {
            UpdateClinicRequest request = UpdateClinicRequest.builder()
                    .name("Nouvelle Clinique")
                    .address("456 Rue Nouvelle")
                    .build();

            when(clinicRepository.findById(testClinic.getId())).thenReturn(Optional.of(testClinic));
            when(clinicRepository.save(any(Clinic.class))).thenReturn(testClinic);
            when(clinicMapper.toDto(testClinic)).thenReturn(testClinicDto);
            when(doctorRepository.findByClinicId(testClinic.getId())).thenReturn(List.of());

            ClinicDto result = clinicService.updateClinic(testClinic.getId(), request);

            assertThat(result).isNotNull();
            verify(clinicMapper).updateEntity(request, testClinic);
            verify(clinicRepository).save(testClinic);
        }

        @Test
        @DisplayName("should throw exception when clinic not found")
        void shouldThrowExceptionWhenNotFound() {
            UUID unknownId = UUID.randomUUID();
            UpdateClinicRequest request = UpdateClinicRequest.builder().build();

            when(clinicRepository.findById(unknownId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> clinicService.updateClinic(unknownId, request))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("deleteClinic")
    class DeleteClinicTests {

        @Test
        @DisplayName("should delete clinic successfully")
        void shouldDeleteClinicSuccessfully() {
            when(clinicRepository.existsById(testClinic.getId())).thenReturn(true);

            clinicService.deleteClinic(testClinic.getId());

            verify(clinicRepository).deleteById(testClinic.getId());
        }

        @Test
        @DisplayName("should throw exception when clinic not found")
        void shouldThrowExceptionWhenNotFound() {
            UUID unknownId = UUID.randomUUID();
            when(clinicRepository.existsById(unknownId)).thenReturn(false);

            assertThatThrownBy(() -> clinicService.deleteClinic(unknownId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

}
