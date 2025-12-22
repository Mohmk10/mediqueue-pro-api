package com.mediqueue.queue.websocket;

import java.util.UUID;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import com.mediqueue.queue.dto.QueueEventDto;
import com.mediqueue.queue.dto.QueueStateDto;
import com.mediqueue.queue.service.QueueService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequiredArgsConstructor
public class QueueWebSocketHandler {

    private final QueueService queueService;

    @MessageMapping("/queue/subscribe/{doctorId}")
    @SendTo("/topic/queue/doctor/{doctorId}")
    public QueueStateDto subscribeToQueue(@DestinationVariable UUID doctorId) {
        log.debug("Client subscribed to queue for doctor: {}", doctorId);
        return queueService.getQueueState(doctorId);
    }

    @MessageMapping("/queue/refresh/{doctorId}")
    @SendTo("/topic/queue/doctor/{doctorId}")
    public QueueEventDto refreshQueue(@DestinationVariable UUID doctorId) {
        log.debug("Queue refresh requested for doctor: {}", doctorId);
        QueueStateDto state = queueService.getQueueState(doctorId);
        return QueueEventDto.queueUpdated(doctorId, state);
    }

}
