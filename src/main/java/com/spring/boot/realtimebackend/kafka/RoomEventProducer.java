package com.spring.boot.realtimebackend.kafka;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.spring.boot.realtimebackend.dtos.RoomEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoomEventProducer {

    private static final String TOPIC = "gg.room.events";

    private final KafkaTemplate<String, byte[]> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publish(RoomEvent event) {
        try {
            byte[] payload = objectMapper.writeValueAsBytes(event);
            kafkaTemplate.send(TOPIC, event.getRoomId(), payload);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to publish Kafka event", e);
        }
    }
}

