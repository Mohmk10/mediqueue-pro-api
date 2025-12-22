package com.mediqueue.queue.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.mediqueue.common.enums.QueueStatus;
import com.mediqueue.queue.dto.QueueEntryDto;
import com.mediqueue.queue.dto.QueueStateDto;
import com.mediqueue.queue.service.QueueService;

@SpringBootTest
@AutoConfigureMockMvc
class QueueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private QueueService queueService;

    private UUID appointmentId;
    private UUID doctorId;
    private UUID entryId;
    private UUID patientId;
    private QueueEntryDto testQueueEntry;

    @BeforeEach
    void setUp() {
        appointmentId = UUID.randomUUID();
        doctorId = UUID.randomUUID();
        entryId = UUID.randomUUID();
        patientId = UUID.randomUUID();

        testQueueEntry = QueueEntryDto.builder()
                .id(entryId)
                .appointmentId(appointmentId)
                .doctorId(doctorId)
                .position(1)
                .status(QueueStatus.WAITING)
                .estimatedWaitMinutes(15)
                .checkedInAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("POST /queue/check-in/{appointmentId}")
    class CheckInTests {

        @Test
        @WithMockUser(roles = "PATIENT")
        @DisplayName("should check in patient")
        void shouldCheckInPatient() throws Exception {
            when(queueService.checkIn(appointmentId)).thenReturn(testQueueEntry);

            mockMvc.perform(post("/queue/check-in/{appointmentId}", appointmentId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.position").value(1));
        }

        @Test
        @WithMockUser(roles = "SECRETARY")
        @DisplayName("should allow secretary to check in")
        void shouldAllowSecretaryToCheckIn() throws Exception {
            when(queueService.checkIn(appointmentId)).thenReturn(testQueueEntry);

            mockMvc.perform(post("/queue/check-in/{appointmentId}", appointmentId))
                    .andExpect(status().isOk());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("should forbid admin to check in")
        void shouldForbidAdminToCheckIn() throws Exception {
            mockMvc.perform(post("/queue/check-in/{appointmentId}", appointmentId))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("POST /queue/call-next/{doctorId}")
    class CallNextTests {

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should call next patient")
        void shouldCallNextPatient() throws Exception {
            testQueueEntry.setStatus(QueueStatus.CALLED);
            when(queueService.callNextPatient(doctorId)).thenReturn(testQueueEntry);

            mockMvc.perform(post("/queue/call-next/{doctorId}", doctorId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @WithMockUser(roles = "PATIENT")
        @DisplayName("should forbid patient to call next")
        void shouldForbidPatientToCallNext() throws Exception {
            mockMvc.perform(post("/queue/call-next/{doctorId}", doctorId))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("POST /queue/start/{entryId}")
    class StartConsultationTests {

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should start consultation")
        void shouldStartConsultation() throws Exception {
            testQueueEntry.setStatus(QueueStatus.IN_CONSULTATION);
            when(queueService.startConsultation(entryId)).thenReturn(testQueueEntry);

            mockMvc.perform(post("/queue/start/{entryId}", entryId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("POST /queue/complete/{entryId}")
    class CompleteConsultationTests {

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should complete consultation")
        void shouldCompleteConsultation() throws Exception {
            testQueueEntry.setStatus(QueueStatus.COMPLETED);
            when(queueService.completeConsultation(entryId)).thenReturn(testQueueEntry);

            mockMvc.perform(post("/queue/complete/{entryId}", entryId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("POST /queue/skip/{entryId}")
    class SkipPatientTests {

        @Test
        @WithMockUser(roles = "SECRETARY")
        @DisplayName("should skip patient")
        void shouldSkipPatient() throws Exception {
            testQueueEntry.setStatus(QueueStatus.SKIPPED);
            when(queueService.skipPatient(entryId)).thenReturn(testQueueEntry);

            mockMvc.perform(post("/queue/skip/{entryId}", entryId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("GET /queue/state/{doctorId}")
    class GetQueueStateTests {

        @Test
        @WithMockUser
        @DisplayName("should get queue state")
        void shouldGetQueueState() throws Exception {
            QueueStateDto stateDto = QueueStateDto.builder()
                    .doctorId(doctorId)
                    .totalWaiting(3)
                    .averageWaitMinutes(20)
                    .waitingList(List.of(testQueueEntry))
                    .build();

            when(queueService.getQueueState(doctorId)).thenReturn(stateDto);

            mockMvc.perform(get("/queue/state/{doctorId}", doctorId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.totalWaiting").value(3));
        }
    }

    @Nested
    @DisplayName("GET /queue/doctor/{doctorId}")
    class GetDoctorQueueTests {

        @Test
        @WithMockUser(roles = "DOCTOR")
        @DisplayName("should get doctor queue")
        void shouldGetDoctorQueue() throws Exception {
            when(queueService.getDoctorQueue(doctorId)).thenReturn(List.of(testQueueEntry));

            mockMvc.perform(get("/queue/doctor/{doctorId}", doctorId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").isArray());
        }

        @Test
        @WithMockUser(roles = "PATIENT")
        @DisplayName("should forbid patient to get doctor queue")
        void shouldForbidPatientToGetDoctorQueue() throws Exception {
            mockMvc.perform(get("/queue/doctor/{doctorId}", doctorId))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("GET /queue/patient/{patientId}")
    class GetPatientQueueStatusTests {

        @Test
        @WithMockUser(roles = "PATIENT")
        @DisplayName("should get patient queue status")
        void shouldGetPatientQueueStatus() throws Exception {
            when(queueService.getPatientQueueStatus(patientId)).thenReturn(testQueueEntry);

            mockMvc.perform(get("/queue/patient/{patientId}", patientId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

}
