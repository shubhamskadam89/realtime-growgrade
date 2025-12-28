package com.spring.boot.realtimebackend.entities.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EventType {

    // ROOM
    ROOM_CREATED(EventCategory.ROOM_LIFECYCLE),
    ROOM_CLOSED(EventCategory.ROOM_LIFECYCLE),

    // PLAYER
    PLAYER_JOINED(EventCategory.PLAYER_LIFECYCLE),
    PLAYER_RECONNECTED(EventCategory.PLAYER_LIFECYCLE),
    PLAYER_LEFT(EventCategory.PLAYER_LIFECYCLE),

    // QUIZ
    QUIZ_STARTED(EventCategory.QUIZ_LIFECYCLE),
    QUIZ_ENDED(EventCategory.QUIZ_LIFECYCLE),

    // QUESTION
    QUESTION_STARTED(EventCategory.QUESTION_LIFECYCLE),
    QUESTION_ENDED(EventCategory.QUESTION_LIFECYCLE),

    // ACTIONS
    ANSWER_SUBMITTED(EventCategory.ACTION),
    SCORE_UPDATED(EventCategory.ACTION),

    // SYSTEM
    ERROR(EventCategory.SYSTEM);

    private final EventCategory category;

    EventType(EventCategory category) {
        this.category = category;
    }

    public EventCategory getCategory() {
        return category;
    }

    @JsonValue
    public String toValue() {
        return name();
    }
}
