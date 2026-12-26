package com.tracking.tracking.kafka.component;

import com.tracking.tracking.alert.service.AlertService;
import com.tracking.tracking.trolley.dto.TrolleyPositionDto;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
@RequiredArgsConstructor
public class AlertConsumer {
    private final JsonMapper jsonMapper;
    private final AlertService alertService;
    private final SimpMessagingTemplate messagingTemplate;

    @KafkaListener(topics = "trolley-positions", groupId = "alerts")
    public void check(ConsumerRecord<String, String> message) {
        TrolleyPositionDto position = jsonMapper.readValue(message.value(), TrolleyPositionDto.class);
        alertService.check(message.key(), position)
                .ifPresent(alert -> messagingTemplate.convertAndSend("/topic/alerts", alert));
    }
}
