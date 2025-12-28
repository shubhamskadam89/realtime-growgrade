package com.spring.boot.realtimebackend.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.spring.boot.realtimebackend.commands.AnswerCommand;
import com.spring.boot.realtimebackend.commands.JoinRoomCommand;
import com.spring.boot.realtimebackend.dtos.RoomEvent;
import com.spring.boot.realtimebackend.entities.enums.EventType;
import com.spring.boot.realtimebackend.kafka.RoomEventProducer;
import com.spring.boot.realtimebackend.services.RoomStateService;
import com.spring.boot.realtimebackend.validation.RoomStateValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Map;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class RoomSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final RoomStateService roomStateService;
    private final RoomEventProducer roomEventProducer;
    private final RoomStateValidator roomStateValidator;

    @MessageMapping("/rooms/{roomId}/join")
    public void joinRoom(
            @DestinationVariable String roomId,
            @Payload(required = false) String payload
    ) {

        JoinRoomCommand command = parseJoinPayload(payload);

        boolean reconnected = roomStateService.reconnectPlayer(
                roomId,
                command.getPlayerId()
        );

        RoomEvent event;

        if (reconnected) {
            event = RoomEvent.of(
                    EventType.PLAYER_RECONNECTED,
                    roomId,
                    Map.of("playerId", command.getPlayerId())
            );
        } else {
            roomStateService.addPlayer(
                    roomId,
                    command.getPlayerId(),
                    command.getDisplayName()
            );

            event = RoomEvent.of(
                    EventType.PLAYER_JOINED,
                    roomId,
                    Map.of(
                            "playerId", command.getPlayerId(),
                            "displayName", command.getDisplayName()
                    )
            );
        }

        roomEventProducer.publish(event);
        messagingTemplate.convertAndSend(
                "/topic/rooms/" + roomId + "/events",
                event
        );
    }



    @MessageMapping("/rooms/{roomId}/answer")
    public void submitAnswer(
            @DestinationVariable String roomId,
            AnswerCommand command
    ) {
        roomStateValidator.validateAnswer(roomId, command);

        boolean accepted = roomStateService.submitAnswer(
                roomId,
                command.getQuestionId(),
                command.getPlayerId(),
                command.getSelectedOption()
        );

        if (!accepted) return;

        RoomEvent event = RoomEvent.of(
                EventType.ANSWER_SUBMITTED,
                roomId,
                Map.of(
                        "playerId", command.getPlayerId(),
                        "questionId", command.getQuestionId(),
                        "selectedOption", command.getSelectedOption()
                )
        );

        roomEventProducer.publish(event);
        messagingTemplate.convertAndSend(
                "/topic/rooms/" + roomId + "/events",
                event
        );
    }
    private JoinRoomCommand parseJoinPayload(String payload) {

        // Case 1: no payload at all
        if (payload == null || payload.isBlank()) {
            return defaultJoinCommand();
        }

        try {
            ObjectMapper mapper = new ObjectMapper();

            // Case 2: array sent ([], [{}], etc)
            if (payload.trim().startsWith("[")) {
                return defaultJoinCommand();
            }

            // Case 3: valid object
            JoinRoomCommand cmd = mapper.readValue(payload, JoinRoomCommand.class);

            // Defensive defaults
            if (cmd.getPlayerId() == null || cmd.getPlayerId().isBlank()) {
                cmd.setPlayerId(UUID.randomUUID().toString());
            }

            if (cmd.getDisplayName() == null || cmd.getDisplayName().isBlank()) {
                cmd.setDisplayName("Guest");
            }

            return cmd;

        } catch (Exception e) {
            // Case 4: garbage payload
            return defaultJoinCommand();
        }
    }

    private JoinRoomCommand defaultJoinCommand() {
        JoinRoomCommand cmd = new JoinRoomCommand();
        cmd.setPlayerId(UUID.randomUUID().toString());
        cmd.setDisplayName("Guest");
        return cmd;
    }

}
