package com.spring.boot.realtimebackend.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.spring.boot.realtimebackend.entities.enums.EventType;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RoomEvent {

    private EventType type;
    private String roomId;
    private long timestamp;
    private Object payload;

    public static RoomEvent of(EventType type, String roomId, Object payload) {
        return RoomEvent.builder()
                .type(type)
                .roomId(roomId)
                .timestamp(Instant.now().toEpochMilli())
                .payload(payload)
                .build();
    }
}
