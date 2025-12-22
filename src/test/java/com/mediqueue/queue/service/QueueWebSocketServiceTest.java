package com.mediqueue.queue.service;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import com.mediqueue.queue.dto.QueueEventDto;

@ExtendWith(MockitoExtension.class)
class QueueWebSocketServiceTest {

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private QueueWebSocketService queueWebSocketService;

    private UUID doctorId;
    private UUID patientId;
    private QueueEventDto testEvent;

    @BeforeEach
    void setUp() {
        doctorId = UUID.randomUUID();
        patientId = UUID.randomUUID();

        testEvent = QueueEventDto.builder()
                .type(QueueEventDto.EventType.QUEUE_UPDATED)
                .doctorId(doctorId)
                .message("Queue updated")
                .build();
    }

    @Nested
    @DisplayName("broadcastToDoctor")
    class BroadcastToDoctorTests {

        @Test
        @DisplayName("should broadcast event to doctor topic")
        void shouldBroadcastEventToDoctorTopic() {
            queueWebSocketService.broadcastToDoctor(doctorId, testEvent);

            String expectedDestination = "/topic/queue/doctor/" + doctorId;
            verify(messagingTemplate).convertAndSend(eq(expectedDestination), eq(testEvent));
        }
    }

    @Nested
    @DisplayName("sendToPatient")
    class SendToPatientTests {

        @Test
        @DisplayName("should send event to patient topic")
        void shouldSendEventToPatientTopic() {
            queueWebSocketService.sendToPatient(patientId, testEvent);

            String expectedDestination = "/topic/queue/patient/" + patientId;
            verify(messagingTemplate).convertAndSend(eq(expectedDestination), eq(testEvent));
        }
    }

    @Nested
    @DisplayName("broadcastToDisplay")
    class BroadcastToDisplayTests {

        @Test
        @DisplayName("should broadcast event to display topic")
        void shouldBroadcastEventToDisplayTopic() {
            queueWebSocketService.broadcastToDisplay(doctorId, testEvent);

            String expectedDestination = "/topic/queue/display/" + doctorId;
            verify(messagingTemplate).convertAndSend(eq(expectedDestination), eq(testEvent));
        }
    }

    @Nested
    @DisplayName("broadcastQueueUpdate")
    class BroadcastQueueUpdateTests {

        @Test
        @DisplayName("should broadcast to both doctor and display")
        void shouldBroadcastToBothDoctorAndDisplay() {
            queueWebSocketService.broadcastQueueUpdate(doctorId, testEvent);

            String doctorDestination = "/topic/queue/doctor/" + doctorId;
            String displayDestination = "/topic/queue/display/" + doctorId;

            verify(messagingTemplate).convertAndSend(eq(doctorDestination), eq(testEvent));
            verify(messagingTemplate).convertAndSend(eq(displayDestination), eq(testEvent));
        }
    }

}
