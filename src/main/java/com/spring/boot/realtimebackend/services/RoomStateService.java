package com.spring.boot.realtimebackend.services;

import com.spring.boot.realtimebackend.entities.enums.RoomStatus;

public interface RoomStateService {

    void addPlayer(String roomId, String playerId, String displayName);

    boolean hasPlayer(String roomId, String playerId);

    boolean submitAnswer(
            String roomId,
            String questionId,
            String playerId,
            int option
    );

    // 🔥 NEW
    boolean reconnectPlayer(String roomId, String playerId);

    void markDisconnected(String roomId, String playerId);

    RoomStatus getRoomStatus(String roomId);

    void setRoomStatus(String roomId, RoomStatus status);

    String getCurrentQuestion(String roomId);

    void setCurrentQuestion(String roomId, String questionId);
}
