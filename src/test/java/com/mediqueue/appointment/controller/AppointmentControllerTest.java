package com.mediqueue.appointment.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
import com.mediqueue.appointment.dto.AppointmentDto;
import com.mediqueue.appointment.dto.AppointmentHistoryDto;
import com.mediqueue.appointment.dto.CancelAppointmentRequest;
import com.mediqueue.appointment.dto.CreateAppointmentRequest;
import com.mediqueue.appointment.dto.UpdateAppointmentRequest;
import com.mediqueue.appointment.service.AppointmentService;
import com.mediqueue.common.dto.PageResponse;
import com.mediqueue.common.enums.AppointmentStatus;
import com.mediqueue.common.enums.AppointmentType;

@SpringBootTest
@AutoConfigureMockMvc
class AppointmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AppointmentService appointmentService;

    private UUID appointmentId;
    private UUID doctorId;
    private AppointmentDto testAppointmentDto;
    private LocalDateTime futureDateTime;

    @BeforeEach
    void setUp() {
        appointmentId = UUID.randomUUID();
        doctorId = UUID.randomUUID();
        futureDateTime = LocalDateTime.now().plusDays(7).withHour(10).withMinute(0);

        testAppointmentDto = AppointmentDto.builder()
                .id(appointmentId)
                .doctor(AppointmentDto.DoctorSummary.builder()
                        .id(doctorId)
                        .fullName("Dr. Test")
                        .speciality("General")
                        .build())
                .scheduledAt(futureDateTime)
                .durationMinutes(30)
                .status(AppointmentStatus.SCHEDULED)
                .type(AppointmentType.FIRST_VISIT)
                .build();
    }

    @Nested
    @DisplayName("POST /appointments")
    class CreateAppointmentTests {

        @Test
        @WithMockUser(roles = "PATIENT")
        @DisplayName("should create appointment with valid request")
        void shouldCreateAppointmentWithValidRequest() throws Exception {
            CreateAppointmentRequest request = CreateAppointmentRequest.builder()
                    .doctorId(doctorId)
                    .scheduledAt(futureDateTime)
                    .type(AppointmentType.FIRST_VISIT)
                    .reason("Consultation générale")
                    .build();

            when(appointmentService.createAppointment(any(CreateAppointmentRequest.class)))
                    .thenReturn(testAppointmentDto);

            mockMvc.perform(post("/appointments")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.id").exists());
        }

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should return 403 when doctor tries to create appointment")
        void shouldReturn403WhenDoctorTriesToCreate() throws Exception {
            CreateAppointmentRequest request = CreateAppointmentRequest.builder()
                    .doctorId(doctorId)
                    .scheduledAt(futureDateTime)
                    .build();

            mockMvc.perform(post("/appointments")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("should return 401 when not authenticated")
        void shouldReturn401WhenNotAuthenticated() throws Exception {
            CreateAppointmentRequest request = CreateAppointmentRequest.builder()
                    .doctorId(doctorId)
                    .scheduledAt(futureDateTime)
                    .build();

            mockMvc.perform(post("/appointments")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("GET /appointments/{id}")
    class GetAppointmentByIdTests {

        @Test
        @WithMockUser
        @DisplayName("should return appointment when found")
        void shouldReturnAppointmentWhenFound() throws Exception {
            when(appointmentService.getAppointmentById(appointmentId))
                    .thenReturn(testAppointmentDto);

            mockMvc.perform(get("/appointments/{id}", appointmentId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.id").value(appointmentId.toString()));
        }
    }

    @Nested
    @DisplayName("GET /appointments/me")
    class GetMyAppointmentsTests {

        @Test
        @WithMockUser(roles = "PATIENT")
        @DisplayName("should return patient appointments")
        void shouldReturnPatientAppointments() throws Exception {
            PageResponse<AppointmentDto> pageResponse = PageResponse.<AppointmentDto>builder()
                    .content(List.of(testAppointmentDto))
                    .page(0)
                    .size(10)
                    .totalElements(1)
                    .totalPages(1)
                    .build();

            when(appointmentService.getMyAppointments(any(Pageable.class)))
                    .thenReturn(pageResponse);

            mockMvc.perform(get("/appointments/me"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.content").isArray());
        }
    }

    @Nested
    @DisplayName("GET /appointments/me/upcoming")
    class GetMyUpcomingAppointmentsTests {

        @Test
        @WithMockUser(roles = "PATIENT")
        @DisplayName("should return upcoming appointments")
        void shouldReturnUpcomingAppointments() throws Exception {
            when(appointmentService.getMyUpcomingAppointments())
                    .thenReturn(List.of(testAppointmentDto));

            mockMvc.perform(get("/appointments/me/upcoming"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").isArray());
        }
    }

    @Nested
    @DisplayName("GET /appointments/doctor/{doctorId}")
    class GetDoctorAppointmentsTests {

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should return doctor appointments")
        void shouldReturnDoctorAppointments() throws Exception {
            PageResponse<AppointmentDto> pageResponse = PageResponse.<AppointmentDto>builder()
                    .content(List.of(testAppointmentDto))
                    .page(0)
                    .size(20)
                    .totalElements(1)
                    .totalPages(1)
                    .build();

            when(appointmentService.getDoctorAppointments(eq(doctorId), any(Pageable.class)))
                    .thenReturn(pageResponse);

            mockMvc.perform(get("/appointments/doctor/{doctorId}", doctorId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @WithMockUser(roles = "PATIENT")
        @DisplayName("should return 403 for patient")
        void shouldReturn403ForPatient() throws Exception {
            mockMvc.perform(get("/appointments/doctor/{doctorId}", doctorId))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("GET /appointments/doctor/{doctorId}/daily")
    class GetDoctorDailyAppointmentsTests {

        @Test
        @WithMockUser(roles = "SECRETARY")
        @DisplayName("should return daily appointments")
        void shouldReturnDailyAppointments() throws Exception {
            LocalDate date = LocalDate.now().plusDays(1);

            when(appointmentService.getDoctorDailyAppointments(doctorId, date))
                    .thenReturn(List.of(testAppointmentDto));

            mockMvc.perform(get("/appointments/doctor/{doctorId}/daily", doctorId)
                            .param("date", date.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("PUT /appointments/{id}")
    class UpdateAppointmentTests {

        @Test
        @WithMockUser(roles = "PATIENT")
        @DisplayName("should update appointment")
        void shouldUpdateAppointment() throws Exception {
            UpdateAppointmentRequest request = UpdateAppointmentRequest.builder()
                    .reason("Mise à jour du motif")
                    .build();

            when(appointmentService.updateAppointment(eq(appointmentId), any(UpdateAppointmentRequest.class)))
                    .thenReturn(testAppointmentDto);

            mockMvc.perform(put("/appointments/{id}", appointmentId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("DELETE /appointments/{id}")
    class CancelAppointmentTests {

        @Test
        @WithMockUser(roles = "PATIENT")
        @DisplayName("should cancel appointment")
        void shouldCancelAppointment() throws Exception {
            CancelAppointmentRequest request = CancelAppointmentRequest.builder()
                    .reason("Empêchement")
                    .build();

            testAppointmentDto.setStatus(AppointmentStatus.CANCELLED);
            when(appointmentService.cancelAppointment(eq(appointmentId), any(CancelAppointmentRequest.class)))
                    .thenReturn(testAppointmentDto);

            mockMvc.perform(delete("/appointments/{id}", appointmentId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("POST /appointments/{id}/confirm")
    class ConfirmAppointmentTests {

        @Test
        @WithMockUser(roles = "PATIENT")
        @DisplayName("should confirm appointment")
        void shouldConfirmAppointment() throws Exception {
            testAppointmentDto.setStatus(AppointmentStatus.CONFIRMED);
            when(appointmentService.confirmAppointment(appointmentId))
                    .thenReturn(testAppointmentDto);

            mockMvc.perform(post("/appointments/{id}/confirm", appointmentId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("POST /appointments/{id}/check-in")
    class CheckInAppointmentTests {

        @Test
        @WithMockUser(roles = "SECRETARY")
        @DisplayName("should check in appointment")
        void shouldCheckInAppointment() throws Exception {
            testAppointmentDto.setStatus(AppointmentStatus.CHECKED_IN);
            when(appointmentService.checkInAppointment(appointmentId))
                    .thenReturn(testAppointmentDto);

            mockMvc.perform(post("/appointments/{id}/check-in", appointmentId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("POST /appointments/{id}/start")
    class StartAppointmentTests {

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should start appointment")
        void shouldStartAppointment() throws Exception {
            testAppointmentDto.setStatus(AppointmentStatus.IN_PROGRESS);
            when(appointmentService.startAppointment(appointmentId))
                    .thenReturn(testAppointmentDto);

            mockMvc.perform(post("/appointments/{id}/start", appointmentId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("POST /appointments/{id}/complete")
    class CompleteAppointmentTests {

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should complete appointment")
        void shouldCompleteAppointment() throws Exception {
            testAppointmentDto.setStatus(AppointmentStatus.COMPLETED);
            when(appointmentService.completeAppointment(appointmentId, "Notes de consultation"))
                    .thenReturn(testAppointmentDto);

            mockMvc.perform(post("/appointments/{id}/complete", appointmentId)
                            .param("notes", "Notes de consultation"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("POST /appointments/{id}/no-show")
    class MarkAsNoShowTests {

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should mark as no show")
        void shouldMarkAsNoShow() throws Exception {
            testAppointmentDto.setStatus(AppointmentStatus.NO_SHOW);
            when(appointmentService.markAsNoShow(appointmentId))
                    .thenReturn(testAppointmentDto);

            mockMvc.perform(post("/appointments/{id}/no-show", appointmentId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("GET /appointments/{id}/history")
    class GetAppointmentHistoryTests {

        @Test
        @WithMockUser
        @DisplayName("should return appointment history")
        void shouldReturnAppointmentHistory() throws Exception {
            AppointmentHistoryDto historyDto = AppointmentHistoryDto.builder()
                    .id(UUID.randomUUID())
                    .appointmentId(appointmentId)
                    .newStatus(AppointmentStatus.CONFIRMED)
                    .build();

            when(appointmentService.getAppointmentHistory(appointmentId))
                    .thenReturn(List.of(historyDto));

            mockMvc.perform(get("/appointments/{id}/history", appointmentId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").isArray());
        }
    }

}
