package com.tracking.tracking.mqtt.component;

import com.tracking.tracking.trolley.dto.TrolleyPositionDto;
import com.tracking.tracking.trolley.service.TrolleyPositionService;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;



@Component
@RequiredArgsConstructor
public class PositionListener {
    private  static final Logger log = LoggerFactory.getLogger(PositionListener.class);
    private final JsonMapper jsonMapper;
    private final Validator validator;
    private final TrolleyPositionService trolleyPositionService;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public void receive(String topic, String json){
        try{
            String code =topic.split("/")[1];
            TrolleyPositionDto position = jsonMapper.readValue(json, TrolleyPositionDto.class);
            if (!validator.validate(position).isEmpty()) {
                log.warn("Position ignored on {}: wrong or missing values", topic);
                return;
            }
            trolleyPositionService.save(code,position);
            kafkaTemplate.send("trolley-positions",code,json)
                    .whenComplete((result,error)->{
                        if(error!=null){
                            log.warn("Position of {} not send to kafka: {}",code,error.getMessage());
                        }
                    });
        } catch(Exception e){
            log.warn("Position ignored on {}: {}", topic, e.getMessage());
        }
    }

}
