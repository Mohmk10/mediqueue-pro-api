package com.mediqueue.clinic.controller;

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
import com.mediqueue.clinic.dto.ClinicDto;
import com.mediqueue.clinic.dto.CreateClinicRequest;
import com.mediqueue.clinic.dto.UpdateClinicRequest;
import com.mediqueue.clinic.service.ClinicService;
import com.mediqueue.common.dto.PageResponse;

@SpringBootTest
@AutoConfigureMockMvc
class ClinicControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClinicService clinicService;

    private UUID clinicId;
    private ClinicDto testClinicDto;

    @BeforeEach
    void setUp() {
        clinicId = UUID.randomUUID();

        testClinicDto = ClinicDto.builder()
                .id(clinicId)
                .name("Clinique Santé Plus")
                .address("123 Rue de la Santé")
                .city("Dakar")
                .phone("+221331234567")
                .email("contact@cliniquesante.sn")
                .isActive(true)
                .build();
    }

    @Nested
    @DisplayName("POST /clinics")
    class CreateClinicTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("should create clinic when admin")
        void shouldCreateClinicWhenAdmin() throws Exception {
            CreateClinicRequest request = CreateClinicRequest.builder()
                    .name("Clinique Santé Plus")
                    .address("123 Rue de la Santé")
                    .city("Dakar")
                    .build();

            when(clinicService.createClinic(any(CreateClinicRequest.class)))
                    .thenReturn(testClinicDto);

            mockMvc.perform(post("/clinics")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.name").value("Clinique Santé Plus"));
        }

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should forbid non-admin to create clinic")
        void shouldForbidNonAdminToCreateClinic() throws Exception {
            CreateClinicRequest request = CreateClinicRequest.builder()
                    .name("Clinique")
                    .address("Address")
                    .city("City")
                    .build();

            mockMvc.perform(post("/clinics")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("GET /clinics/{id}")
    class GetClinicByIdTests {

        @Test
        @WithMockUser
        @DisplayName("should get clinic by id")
        void shouldGetClinicById() throws Exception {
            when(clinicService.getClinicById(clinicId)).thenReturn(testClinicDto);

            mockMvc.perform(get("/clinics/{id}", clinicId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.id").value(clinicId.toString()));
        }
    }

    @Nested
    @DisplayName("GET /clinics")
    class GetAllClinicsTests {

        @Test
        @WithMockUser
        @DisplayName("should get all clinics paginated")
        void shouldGetAllClinicsPaginated() throws Exception {
            PageResponse<ClinicDto> pageResponse = PageResponse.<ClinicDto>builder()
                    .content(List.of(testClinicDto))
                    .page(0)
                    .size(20)
                    .totalElements(1)
                    .totalPages(1)
                    .build();

            when(clinicService.getAllClinics(any(Pageable.class))).thenReturn(pageResponse);

            mockMvc.perform(get("/clinics"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.content").isArray());
        }
    }

    @Nested
    @DisplayName("GET /clinics/search")
    class SearchClinicsTests {

        @Test
        @WithMockUser
        @DisplayName("should search clinics")
        void shouldSearchClinics() throws Exception {
            PageResponse<ClinicDto> pageResponse = PageResponse.<ClinicDto>builder()
                    .content(List.of(testClinicDto))
                    .page(0)
                    .size(20)
                    .totalElements(1)
                    .totalPages(1)
                    .build();

            when(clinicService.searchClinics(eq("santé"), any(Pageable.class)))
                    .thenReturn(pageResponse);

            mockMvc.perform(get("/clinics/search")
                            .param("q", "santé"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("GET /clinics/cities")
    class GetAllCitiesTests {

        @Test
        @WithMockUser
        @DisplayName("should get all cities")
        void shouldGetAllCities() throws Exception {
            when(clinicService.getAllCities()).thenReturn(List.of("Dakar", "Thiès", "Saint-Louis"));

            mockMvc.perform(get("/clinics/cities"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").isArray())
                    .andExpect(jsonPath("$.data[0]").value("Dakar"));
        }
    }

    @Nested
    @DisplayName("GET /clinics/city/{city}")
    class GetClinicsByCityTests {

        @Test
        @WithMockUser
        @DisplayName("should get clinics by city")
        void shouldGetClinicsByCity() throws Exception {
            when(clinicService.getClinicsByCity("Dakar")).thenReturn(List.of(testClinicDto));

            mockMvc.perform(get("/clinics/city/{city}", "Dakar"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").isArray());
        }
    }

    @Nested
    @DisplayName("PUT /clinics/{id}")
    class UpdateClinicTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("should update clinic when admin")
        void shouldUpdateClinicWhenAdmin() throws Exception {
            UpdateClinicRequest request = UpdateClinicRequest.builder()
                    .name("Clinique Santé Plus Updated")
                    .build();

            testClinicDto.setName("Clinique Santé Plus Updated");
            when(clinicService.updateClinic(eq(clinicId), any(UpdateClinicRequest.class)))
                    .thenReturn(testClinicDto);

            mockMvc.perform(put("/clinics/{id}", clinicId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @WithMockUser(roles = "SECRETARY")
        @DisplayName("should forbid non-admin to update clinic")
        void shouldForbidNonAdminToUpdateClinic() throws Exception {
            UpdateClinicRequest request = UpdateClinicRequest.builder()
                    .name("Updated")
                    .build();

            mockMvc.perform(put("/clinics/{id}", clinicId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("DELETE /clinics/{id}")
    class DeleteClinicTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("should delete clinic when admin")
        void shouldDeleteClinicWhenAdmin() throws Exception {
            doNothing().when(clinicService).deleteClinic(clinicId);

            mockMvc.perform(delete("/clinics/{id}", clinicId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @WithMockUser(roles = "PATIENT")
        @DisplayName("should forbid non-admin to delete clinic")
        void shouldForbidNonAdminToDeleteClinic() throws Exception {
            mockMvc.perform(delete("/clinics/{id}", clinicId))
                    .andExpect(status().isForbidden());
        }
    }

}
