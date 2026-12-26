package com.tracking.tracking.mqtt.config;

import com.hivemq.client.mqtt.mqtt5.Mqtt5Client;
import com.tracking.tracking.mqtt.component.PositionListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.mqtt.client.core.Mqtt5ClientManager;
import org.springframework.integration.mqtt.client.inbound.Mqtt5MessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.client.support.MqttHeaders;

@Configuration
@ConditionalOnBooleanProperty("app.mqtt.enabled")
public class MqttConfig {
    private static final Logger log = LoggerFactory.getLogger(MqttConfig.class);

    @Bean
    public Mqtt5ClientManager mqttClient(@Value("${app.mqtt.host}") String host,
                                         @Value("${app.mqtt.port}") int port) {
        return new Mqtt5ClientManager(Mqtt5Client.builder()
                .serverHost(host)
                .serverPort(port)
                .automaticReconnectWithDefaultConfig()
                .build()
                .getConfig());
    }

    @Bean
    public IntegrationFlow positionFlow(Mqtt5ClientManager mqttClient, PositionListener positionListener) {
        var positions = new Mqtt5MessageDrivenChannelAdapter(mqttClient, "trolley/+/position");
        positions.setPayloadType(String.class);

        return IntegrationFlow.from(positions)
                .handle(message -> positionListener.receive(
                        (String) message.getHeaders().get(MqttHeaders.RECEIVED_TOPIC),
                        (String) message.getPayload()))
                .get();
    }
}