package com.mediqueue.user.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mediqueue.common.dto.PageResponse;
import com.mediqueue.user.dto.CreateDoctorRequest;
import com.mediqueue.user.dto.DoctorDto;
import com.mediqueue.user.dto.UpdateDoctorRequest;
import com.mediqueue.user.service.DoctorService;

@SpringBootTest
@AutoConfigureMockMvc
class DoctorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DoctorService doctorService;

    private UUID doctorId;
    private UUID clinicId;
    private DoctorDto testDoctorDto;

    @BeforeEach
    void setUp() {
        doctorId = UUID.randomUUID();
        clinicId = UUID.randomUUID();

        testDoctorDto = DoctorDto.builder()
                .id(doctorId)
                .firstName("Dr Jean")
                .lastName("Martin")
                .email("dr.martin@email.com")
                .speciality("Cardiologie")
                .licenseNumber("MED123456")
                .isAcceptingPatients(true)
                .consultationDurationMinutes(30)
                .build();
    }

    @Nested
    @DisplayName("POST /doctors")
    class CreateDoctorTests {

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should create doctor profile")
        void shouldCreateDoctorProfile() throws Exception {
            CreateDoctorRequest request = CreateDoctorRequest.builder()
                    .firstName("Dr Jean")
                    .lastName("Martin")
                    .speciality("Cardiologie")
                    .licenseNumber("MED123456")
                    .build();

            when(doctorService.createDoctor(any(CreateDoctorRequest.class)))
                    .thenReturn(testDoctorDto);

            mockMvc.perform(post("/doctors")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.speciality").value("Cardiologie"));
        }

        @Test
        @WithMockUser(roles = "PATIENT")
        @DisplayName("should forbid non-doctor to create profile")
        void shouldForbidNonDoctorToCreate() throws Exception {
            CreateDoctorRequest request = CreateDoctorRequest.builder()
                    .firstName("Dr")
                    .lastName("Test")
                    .speciality("Test")
                    .licenseNumber("TEST123")
                    .build();

            mockMvc.perform(post("/doctors")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("GET /doctors/me")
    class GetCurrentDoctorProfileTests {

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should get current doctor profile")
        void shouldGetCurrentDoctorProfile() throws Exception {
            when(doctorService.getCurrentDoctorProfile()).thenReturn(testDoctorDto);

            mockMvc.perform(get("/doctors/me"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.firstName").value("Dr Jean"));
        }
    }

    @Nested
    @DisplayName("PUT /doctors/me")
    class UpdateCurrentDoctorProfileTests {

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should update current doctor profile")
        void shouldUpdateCurrentDoctorProfile() throws Exception {
            UpdateDoctorRequest request = UpdateDoctorRequest.builder()
                    .bio("Cardiologue expérimenté")
                    .build();

            testDoctorDto.setBio("Cardiologue expérimenté");
            when(doctorService.updateCurrentDoctorProfile(any(UpdateDoctorRequest.class)))
                    .thenReturn(testDoctorDto);

            mockMvc.perform(put("/doctors/me")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("GET /doctors/{id}")
    class GetDoctorByIdTests {

        @Test
        @WithMockUser
        @DisplayName("should get doctor by id (public)")
        void shouldGetDoctorById() throws Exception {
            when(doctorService.getDoctorById(doctorId)).thenReturn(testDoctorDto);

            mockMvc.perform(get("/doctors/{id}", doctorId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.id").value(doctorId.toString()));
        }
    }

    @Nested
    @DisplayName("GET /doctors")
    class GetAllDoctorsTests {

        @Test
        @WithMockUser
        @DisplayName("should get all doctors (public)")
        void shouldGetAllDoctors() throws Exception {
            PageResponse<DoctorDto> pageResponse = PageResponse.<DoctorDto>builder()
                    .content(List.of(testDoctorDto))
                    .page(0)
                    .size(20)
                    .totalElements(1)
                    .totalPages(1)
                    .build();

            when(doctorService.getAllDoctors(any(Pageable.class))).thenReturn(pageResponse);

            mockMvc.perform(get("/doctors"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.content").isArray());
        }
    }

    @Nested
    @DisplayName("GET /doctors/search")
    class SearchDoctorsTests {

        @Test
        @WithMockUser
        @DisplayName("should search doctors")
        void shouldSearchDoctors() throws Exception {
            PageResponse<DoctorDto> pageResponse = PageResponse.<DoctorDto>builder()
                    .content(List.of(testDoctorDto))
                    .page(0)
                    .size(20)
                    .totalElements(1)
                    .totalPages(1)
                    .build();

            when(doctorService.searchDoctors(eq("cardio"), any(Pageable.class)))
                    .thenReturn(pageResponse);

            mockMvc.perform(get("/doctors/search")
                            .param("q", "cardio"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("GET /doctors/specialities")
    class GetAllSpecialitiesTests {

        @Test
        @WithMockUser
        @DisplayName("should get all specialities")
        void shouldGetAllSpecialities() throws Exception {
            when(doctorService.getAllSpecialities())
                    .thenReturn(List.of("Cardiologie", "Dermatologie", "Généraliste"));

            mockMvc.perform(get("/doctors/specialities"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").isArray())
                    .andExpect(jsonPath("$.data[0]").value("Cardiologie"));
        }
    }

    @Nested
    @DisplayName("GET /doctors/speciality/{speciality}")
    class GetDoctorsBySpecialityTests {

        @Test
        @WithMockUser
        @DisplayName("should get doctors by speciality")
        void shouldGetDoctorsBySpeciality() throws Exception {
            when(doctorService.getDoctorsBySpeciality("Cardiologie"))
                    .thenReturn(List.of(testDoctorDto));

            mockMvc.perform(get("/doctors/speciality/{speciality}", "Cardiologie"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").isArray());
        }
    }

    @Nested
    @DisplayName("GET /doctors/clinic/{clinicId}")
    class GetDoctorsByClinicTests {

        @Test
        @WithMockUser
        @DisplayName("should get doctors by clinic")
        void shouldGetDoctorsByClinic() throws Exception {
            when(doctorService.getDoctorsByClinic(clinicId))
                    .thenReturn(List.of(testDoctorDto));

            mockMvc.perform(get("/doctors/clinic/{clinicId}", clinicId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").isArray());
        }
    }

    @Nested
    @DisplayName("PUT /doctors/{id}")
    class UpdateDoctorTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("should update doctor when admin")
        void shouldUpdateDoctorWhenAdmin() throws Exception {
            UpdateDoctorRequest request = UpdateDoctorRequest.builder()
                    .bio("Updated bio")
                    .build();

            when(doctorService.updateDoctor(eq(doctorId), any(UpdateDoctorRequest.class)))
                    .thenReturn(testDoctorDto);

            mockMvc.perform(put("/doctors/{id}", doctorId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should forbid non-admin to update other doctor")
        void shouldForbidNonAdminToUpdateOtherDoctor() throws Exception {
            UpdateDoctorRequest request = UpdateDoctorRequest.builder()
                    .bio("Updated bio")
                    .build();

            mockMvc.perform(put("/doctors/{id}", doctorId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("DELETE /doctors/{id}")
    class DeleteDoctorTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("should delete doctor when admin")
        void shouldDeleteDoctorWhenAdmin() throws Exception {
            doNothing().when(doctorService).deleteDoctor(doctorId);

            mockMvc.perform(delete("/doctors/{id}", doctorId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @WithMockUser(roles = "SECRETARY")
        @DisplayName("should forbid non-admin to delete doctor")
        void shouldForbidNonAdminToDeleteDoctor() throws Exception {
            mockMvc.perform(delete("/doctors/{id}", doctorId))
                    .andExpect(status().isForbidden());
        }
    }

}
