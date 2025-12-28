package com.spring.boot.realtimebackend.kafka;

import com.spring.boot.realtimebackend.dtos.RoomEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RoomEventConsumer {

    @KafkaListener(
            topics = "gg.room.events",
            groupId = "realtime-backend"
    )
    public void consume(RoomEvent event) {
        log.info("KAFKA EVENT RECEIVED: type={}, roomId={}",
                event.getType(),
                event.getRoomId()
        );
    }
}
