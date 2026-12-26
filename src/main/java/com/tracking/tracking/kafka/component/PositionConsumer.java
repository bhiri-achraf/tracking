package com.tracking.tracking.kafka.component;

import com.tracking.tracking.trolley.dto.TrolleyPositionDto;
import com.tracking.tracking.trolley.dto.TrolleyPositionResponse;
import com.tracking.tracking.trolley.service.TrolleyPositionService;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
@RequiredArgsConstructor
public class PositionConsumer {
    private  final JsonMapper jsonMapper;
    private final TrolleyPositionService trolleyPositionService;
    private final SimpMessagingTemplate messagingTemplate;

    @KafkaListener(topics = "trolley-positions", groupId = "tracking")
    public void save(ConsumerRecord<String,String> message){
        TrolleyPositionDto position = jsonMapper.readValue(message.value(), TrolleyPositionDto.class);
        TrolleyPositionResponse saved = trolleyPositionService.save(message.key(), position);
        messagingTemplate.convertAndSend("/topic/positions", saved);
    }
}
