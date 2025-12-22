package com.mediqueue.queue.service;

import java.util.UUID;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.mediqueue.queue.dto.QueueEventDto;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class QueueWebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    private static final String DOCTOR_QUEUE_TOPIC = "/topic/queue/doctor/";
    private static final String PATIENT_QUEUE_TOPIC = "/topic/queue/patient/";
    private static final String DISPLAY_QUEUE_TOPIC = "/topic/queue/display/";

    public void broadcastToDoctor(UUID doctorId, QueueEventDto event) {
        String destination = DOCTOR_QUEUE_TOPIC + doctorId;
        messagingTemplate.convertAndSend(destination, event);
        log.debug("Broadcast to doctor {}: {}", doctorId, event.getType());
    }

    public void sendToPatient(UUID patientId, QueueEventDto event) {
        String destination = PATIENT_QUEUE_TOPIC + patientId;
        messagingTemplate.convertAndSend(destination, event);
        log.debug("Sent to patient {}: {}", patientId, event.getType());
    }

    public void broadcastToDisplay(UUID doctorId, QueueEventDto event) {
        String destination = DISPLAY_QUEUE_TOPIC + doctorId;
        messagingTemplate.convertAndSend(destination, event);
        log.debug("Broadcast to display {}: {}", doctorId, event.getType());
    }

    public void broadcastQueueUpdate(UUID doctorId, QueueEventDto event) {
        broadcastToDoctor(doctorId, event);
        broadcastToDisplay(doctorId, event);
    }

}
