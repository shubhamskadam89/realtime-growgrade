package com.spring.boot.realtimebackend.service;


public interface RoomStateService {


    void addPlayer(String roomId, String playerId, String displayName);

    boolean hasPlayer(String roomId, String playerId);

    boolean submitAnswer(
            String roomId,
            String questionId,
            String playerId,
            int option
    );

    void updateRoomStatus(String roomId, String status);
}
