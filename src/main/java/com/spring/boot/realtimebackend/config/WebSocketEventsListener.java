package com.spring.boot.realtimebackend.config;

import com.spring.boot.realtimebackend.services.RoomStateService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
@RequiredArgsConstructor
public class WebSocketEventsListener {

    private final RoomStateService roomStateService;

    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());

        String roomId = accessor.getFirstNativeHeader("roomId");
        String playerId = accessor.getFirstNativeHeader("playerId");

        if (roomId != null && playerId != null) {
            roomStateService.markDisconnected(roomId, playerId);
        }
    }
}
