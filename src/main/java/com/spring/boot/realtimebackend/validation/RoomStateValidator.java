package com.spring.boot.realtimebackend.validation;

import com.spring.boot.realtimebackend.commands.AnswerCommand;
import com.spring.boot.realtimebackend.entities.enums.RoomStatus;
import com.spring.boot.realtimebackend.services.RoomStateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoomStateValidator {

    private final RoomStateService roomStateService;

    public void validateAnswer(String roomId, AnswerCommand cmd) {

        if (!roomStateService.hasPlayer(roomId, cmd.getPlayerId())) {
            throw new IllegalStateException("Player not in room");
        }

        if (roomStateService.getRoomStatus(roomId) != RoomStatus.QUESTION_OPEN) {
            throw new IllegalStateException("Question not open");
        }

        String activeQuestion = roomStateService.getCurrentQuestion(roomId);
        if (!cmd.getQuestionId().equals(activeQuestion)) {
            throw new IllegalStateException("Invalid question");
        }
    }
}
