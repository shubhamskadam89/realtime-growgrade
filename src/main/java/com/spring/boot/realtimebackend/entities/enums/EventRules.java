package com.spring.boot.realtimebackend.entities.enums;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class EventRules {

    private static final Map<EventType, Set<EventOrigin>> RULES =
            new EnumMap<>(EventType.class);

    static {
        // CLIENT allowed
        allow(EventType.ANSWER_SUBMITTED, EventOrigin.CLIENT);

        // SERVER only
        serverOnly(
                EventType.PLAYER_JOINED,
                EventType.PLAYER_LEFT,
                EventType.ROOM_CREATED,
                EventType.ROOM_CLOSED,
                EventType.QUIZ_STARTED,
                EventType.QUIZ_ENDED,
                EventType.QUESTION_STARTED,
                EventType.QUESTION_ENDED,
                EventType.SCORE_UPDATED,
                EventType.ERROR
        );
    }

    private static void allow(EventType type, EventOrigin origin) {
        RULES.computeIfAbsent(type, k -> EnumSet.noneOf(EventOrigin.class))
                .add(origin);
    }

    private static void serverOnly(EventType... types) {
        for (EventType type : types) {
            RULES.put(type, EnumSet.of(EventOrigin.SERVER));
        }
    }

    public static boolean isAllowed(EventType type, EventOrigin origin) {
        return RULES.getOrDefault(type, Set.of()).contains(origin);
    }

    private EventRules() {}
}
