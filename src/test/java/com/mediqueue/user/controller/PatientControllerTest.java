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

import java.time.LocalDate;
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
import com.mediqueue.common.enums.Gender;
import com.mediqueue.user.dto.CreatePatientRequest;
import com.mediqueue.user.dto.PatientDto;
import com.mediqueue.user.dto.UpdatePatientRequest;
import com.mediqueue.user.service.PatientService;

@SpringBootTest
@AutoConfigureMockMvc
class PatientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PatientService patientService;

    private UUID patientId;
    private PatientDto testPatientDto;

    @BeforeEach
    void setUp() {
        patientId = UUID.randomUUID();

        testPatientDto = PatientDto.builder()
                .id(patientId)
                .firstName("Jean")
                .lastName("Dupont")
                .email("jean.dupont@email.com")
                .phone("+221771234567")
                .birthDate(LocalDate.of(1990, 5, 15))
                .gender(Gender.MALE)
                .city("Dakar")
                .build();
    }

    @Nested
    @DisplayName("POST /patients")
    class CreatePatientTests {

        @Test
        @WithMockUser(roles = "PATIENT")
        @DisplayName("should create patient profile")
        void shouldCreatePatientProfile() throws Exception {
            CreatePatientRequest request = CreatePatientRequest.builder()
                    .firstName("Jean")
                    .lastName("Dupont")
                    .birthDate(LocalDate.of(1990, 5, 15))
                    .gender(Gender.MALE)
                    .build();

            when(patientService.createPatient(any(CreatePatientRequest.class)))
                    .thenReturn(testPatientDto);

            mockMvc.perform(post("/patients")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.firstName").value("Jean"));
        }

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should forbid non-patient to create profile")
        void shouldForbidNonPatientToCreate() throws Exception {
            CreatePatientRequest request = CreatePatientRequest.builder()
                    .firstName("Jean")
                    .lastName("Dupont")
                    .build();

            mockMvc.perform(post("/patients")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("GET /patients/me")
    class GetCurrentPatientProfileTests {

        @Test
        @WithMockUser(roles = "PATIENT")
        @DisplayName("should get current patient profile")
        void shouldGetCurrentPatientProfile() throws Exception {
            when(patientService.getCurrentPatientProfile()).thenReturn(testPatientDto);

            mockMvc.perform(get("/patients/me"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.firstName").value("Jean"));
        }

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should forbid non-patient to get their profile")
        void shouldForbidNonPatientToGetProfile() throws Exception {
            mockMvc.perform(get("/patients/me"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("PUT /patients/me")
    class UpdateCurrentPatientProfileTests {

        @Test
        @WithMockUser(roles = "PATIENT")
        @DisplayName("should update current patient profile")
        void shouldUpdateCurrentPatientProfile() throws Exception {
            UpdatePatientRequest request = UpdatePatientRequest.builder()
                    .city("Thiès")
                    .build();

            testPatientDto.setCity("Thiès");
            when(patientService.updateCurrentPatientProfile(any(UpdatePatientRequest.class)))
                    .thenReturn(testPatientDto);

            mockMvc.perform(put("/patients/me")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("GET /patients/{id}")
    class GetPatientByIdTests {

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should get patient by id")
        void shouldGetPatientById() throws Exception {
            when(patientService.getPatientById(patientId)).thenReturn(testPatientDto);

            mockMvc.perform(get("/patients/{id}", patientId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.id").value(patientId.toString()));
        }

        @Test
        @WithMockUser(roles = "PATIENT")
        @DisplayName("should forbid patient to get other patient")
        void shouldForbidPatientToGetOther() throws Exception {
            mockMvc.perform(get("/patients/{id}", patientId))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("GET /patients")
    class GetAllPatientsTests {

        @Test
        @WithMockUser(roles = "SECRETARY")
        @DisplayName("should get all patients")
        void shouldGetAllPatients() throws Exception {
            PageResponse<PatientDto> pageResponse = PageResponse.<PatientDto>builder()
                    .content(List.of(testPatientDto))
                    .page(0)
                    .size(20)
                    .totalElements(1)
                    .totalPages(1)
                    .build();

            when(patientService.getAllPatients(any(Pageable.class))).thenReturn(pageResponse);

            mockMvc.perform(get("/patients"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.content").isArray());
        }
    }

    @Nested
    @DisplayName("GET /patients/search")
    class SearchPatientsTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("should search patients")
        void shouldSearchPatients() throws Exception {
            PageResponse<PatientDto> pageResponse = PageResponse.<PatientDto>builder()
                    .content(List.of(testPatientDto))
                    .page(0)
                    .size(20)
                    .totalElements(1)
                    .totalPages(1)
                    .build();

            when(patientService.searchPatients(eq("dupont"), any(Pageable.class)))
                    .thenReturn(pageResponse);

            mockMvc.perform(get("/patients/search")
                            .param("q", "dupont"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("PUT /patients/{id}")
    class UpdatePatientTests {

        @Test
        @WithMockUser(roles = "SECRETARY")
        @DisplayName("should update patient")
        void shouldUpdatePatient() throws Exception {
            UpdatePatientRequest request = UpdatePatientRequest.builder()
                    .city("Saint-Louis")
                    .build();

            testPatientDto.setCity("Saint-Louis");
            when(patientService.updatePatient(eq(patientId), any(UpdatePatientRequest.class)))
                    .thenReturn(testPatientDto);

            mockMvc.perform(put("/patients/{id}", patientId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should forbid doctor to update patient")
        void shouldForbidDoctorToUpdatePatient() throws Exception {
            UpdatePatientRequest request = UpdatePatientRequest.builder()
                    .city("Dakar")
                    .build();

            mockMvc.perform(put("/patients/{id}", patientId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("DELETE /patients/{id}")
    class DeletePatientTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("should delete patient when admin")
        void shouldDeletePatientWhenAdmin() throws Exception {
            doNothing().when(patientService).deletePatient(patientId);

            mockMvc.perform(delete("/patients/{id}", patientId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @WithMockUser(roles = "SECRETARY")
        @DisplayName("should forbid non-admin to delete patient")
        void shouldForbidNonAdminToDeletePatient() throws Exception {
            mockMvc.perform(delete("/patients/{id}", patientId))
                    .andExpect(status().isForbidden());
        }
    }

}
