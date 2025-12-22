package com.mediqueue.schedule.controller;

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
import java.time.LocalTime;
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
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mediqueue.common.enums.DayOfWeek;
import com.mediqueue.schedule.dto.CreateWorkingHoursRequest;
import com.mediqueue.schedule.dto.DailyScheduleDto;
import com.mediqueue.schedule.dto.TimeSlotDto;
import com.mediqueue.schedule.dto.WorkingHoursDto;
import com.mediqueue.schedule.service.ScheduleService;

@SpringBootTest
@AutoConfigureMockMvc
class ScheduleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ScheduleService scheduleService;

    private UUID doctorId;
    private UUID workingHoursId;
    private WorkingHoursDto testWorkingHoursDto;

    @BeforeEach
    void setUp() {
        doctorId = UUID.randomUUID();
        workingHoursId = UUID.randomUUID();

        testWorkingHoursDto = WorkingHoursDto.builder()
                .id(workingHoursId)
                .doctorId(doctorId)
                .dayOfWeek(DayOfWeek.MONDAY)
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(17, 0))
                .slotDurationMinutes(30)
                .isActive(true)
                .build();
    }

    @Nested
    @DisplayName("POST /schedules/working-hours")
    class CreateWorkingHoursTests {

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should create working hours")
        void shouldCreateWorkingHours() throws Exception {
            CreateWorkingHoursRequest request = CreateWorkingHoursRequest.builder()
                    .dayOfWeek(DayOfWeek.MONDAY)
                    .startTime(LocalTime.of(8, 0))
                    .endTime(LocalTime.of(17, 0))
                    .slotDurationMinutes(30)
                    .build();

            when(scheduleService.createWorkingHours(any(CreateWorkingHoursRequest.class)))
                    .thenReturn(testWorkingHoursDto);

            mockMvc.perform(post("/schedules/working-hours")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @WithMockUser(roles = "PATIENT")
        @DisplayName("should forbid non-doctor to create working hours")
        void shouldForbidNonDoctorToCreateWorkingHours() throws Exception {
            CreateWorkingHoursRequest request = CreateWorkingHoursRequest.builder()
                    .dayOfWeek(DayOfWeek.MONDAY)
                    .startTime(LocalTime.of(8, 0))
                    .endTime(LocalTime.of(17, 0))
                    .build();

            mockMvc.perform(post("/schedules/working-hours")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("POST /schedules/working-hours/bulk")
    class CreateBulkWorkingHoursTests {

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should create bulk working hours")
        void shouldCreateBulkWorkingHours() throws Exception {
            List<CreateWorkingHoursRequest> requests = List.of(
                    CreateWorkingHoursRequest.builder()
                            .dayOfWeek(DayOfWeek.MONDAY)
                            .startTime(LocalTime.of(8, 0))
                            .endTime(LocalTime.of(17, 0))
                            .build(),
                    CreateWorkingHoursRequest.builder()
                            .dayOfWeek(DayOfWeek.TUESDAY)
                            .startTime(LocalTime.of(8, 0))
                            .endTime(LocalTime.of(17, 0))
                            .build()
            );

            when(scheduleService.createBulkWorkingHours(any()))
                    .thenReturn(List.of(testWorkingHoursDto));

            mockMvc.perform(post("/schedules/working-hours/bulk")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requests)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").isArray());
        }
    }

    @Nested
    @DisplayName("GET /schedules/working-hours/me")
    class GetMyWorkingHoursTests {

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should get my working hours")
        void shouldGetMyWorkingHours() throws Exception {
            when(scheduleService.getMyWorkingHours()).thenReturn(List.of(testWorkingHoursDto));

            mockMvc.perform(get("/schedules/working-hours/me"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").isArray());
        }
    }

    @Nested
    @DisplayName("GET /schedules/working-hours/doctor/{doctorId}")
    class GetDoctorWorkingHoursTests {

        @Test
        @WithMockUser
        @DisplayName("should get doctor working hours (public)")
        void shouldGetDoctorWorkingHours() throws Exception {
            when(scheduleService.getWorkingHours(doctorId)).thenReturn(List.of(testWorkingHoursDto));

            mockMvc.perform(get("/schedules/working-hours/doctor/{doctorId}", doctorId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("PUT /schedules/working-hours/{id}")
    class UpdateWorkingHoursTests {

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should update working hours")
        void shouldUpdateWorkingHours() throws Exception {
            CreateWorkingHoursRequest request = CreateWorkingHoursRequest.builder()
                    .dayOfWeek(DayOfWeek.MONDAY)
                    .startTime(LocalTime.of(9, 0))
                    .endTime(LocalTime.of(18, 0))
                    .build();

            when(scheduleService.updateWorkingHours(eq(workingHoursId), any(CreateWorkingHoursRequest.class)))
                    .thenReturn(testWorkingHoursDto);

            mockMvc.perform(put("/schedules/working-hours/{id}", workingHoursId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("DELETE /schedules/working-hours/{id}")
    class DeleteWorkingHoursTests {

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should delete working hours")
        void shouldDeleteWorkingHours() throws Exception {
            doNothing().when(scheduleService).deleteWorkingHours(workingHoursId);

            mockMvc.perform(delete("/schedules/working-hours/{id}", workingHoursId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("GET /schedules/daily/{doctorId}")
    class GetDailyScheduleTests {

        @Test
        @WithMockUser
        @DisplayName("should get daily schedule")
        void shouldGetDailySchedule() throws Exception {
            LocalDate date = LocalDate.now().plusDays(1);
            DailyScheduleDto dailySchedule = DailyScheduleDto.builder()
                    .doctorId(doctorId)
                    .date(date)
                    .availableSlots(List.of())
                    .build();

            when(scheduleService.getDailySchedule(doctorId, date)).thenReturn(dailySchedule);

            mockMvc.perform(get("/schedules/daily/{doctorId}", doctorId)
                            .param("date", date.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("GET /schedules/weekly/{doctorId}")
    class GetWeeklyScheduleTests {

        @Test
        @WithMockUser
        @DisplayName("should get weekly schedule")
        void shouldGetWeeklySchedule() throws Exception {
            LocalDate startDate = LocalDate.now().plusDays(1);

            when(scheduleService.getWeeklySchedule(doctorId, startDate))
                    .thenReturn(List.of());

            mockMvc.perform(get("/schedules/weekly/{doctorId}", doctorId)
                            .param("startDate", startDate.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").isArray());
        }
    }

    @Nested
    @DisplayName("GET /schedules/available-slots/{doctorId}")
    class GetAvailableSlotsTests {

        @Test
        @WithMockUser
        @DisplayName("should get available slots")
        void shouldGetAvailableSlots() throws Exception {
            LocalDate date = LocalDate.now().plusDays(1);
            TimeSlotDto slot = TimeSlotDto.builder()
                    .startTime(LocalTime.of(10, 0))
                    .endTime(LocalTime.of(10, 30))
                    .isAvailable(true)
                    .build();

            when(scheduleService.getAvailableSlots(doctorId, date))
                    .thenReturn(List.of(slot));

            mockMvc.perform(get("/schedules/available-slots/{doctorId}", doctorId)
                            .param("date", date.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").isArray());
        }
    }

}
