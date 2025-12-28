package com.spring.boot.realtimebackend.services.impl;

import com.spring.boot.realtimebackend.entities.enums.RoomStatus;
import com.spring.boot.realtimebackend.services.RoomStateService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RedisRoomStateService implements RoomStateService {

    private static final Duration ROOM_TTL = Duration.ofHours(1);

    private final StringRedisTemplate redis;

    private String roomKey(String roomId) {
        return "room:" + roomId;
    }

    private String playersKey(String roomId) {
        return "room:" + roomId + ":players";
    }

    private String playerKey(String roomId, String playerId) {
        return "room:" + roomId + ":player:" + playerId;
    }

    private String answersKey(String roomId, String questionId) {
        return "room:" + roomId + ":answers:" + questionId;
    }

    // -------------------------
    // PLAYER
    // -------------------------

    @Override
    public void addPlayer(String roomId, String playerId, String displayName) {

        redis.opsForSet().add(playersKey(roomId), playerId);

        redis.opsForHash().putAll(
                playerKey(roomId, playerId),
                Map.of(
                        "displayName", displayName,
                        "connected", "true",
                        "joinedAt", String.valueOf(System.currentTimeMillis()),
                        "score", "0"
                )
        );

        // Initialize room if missing
        redis.opsForHash().putIfAbsent(roomKey(roomId), "status", RoomStatus.LOBBY.name());

        refreshTtl(roomId, playerId);
    }

    @Override
    public boolean hasPlayer(String roomId, String playerId) {
        return Boolean.TRUE.equals(
                redis.opsForSet().isMember(playersKey(roomId), playerId)
        );
    }

    // -------------------------
    // ROOM STATE
    // -------------------------

    @Override
    public RoomStatus getRoomStatus(String roomId) {
        String value = (String) redis.opsForHash().get(roomKey(roomId), "status");
        return value == null ? RoomStatus.LOBBY : RoomStatus.valueOf(value);
    }

    @Override
    public void setRoomStatus(String roomId, RoomStatus status) {
        redis.opsForHash().put(roomKey(roomId), "status", status.name());
        redis.expire(roomKey(roomId), ROOM_TTL);
    }

    @Override
    public String getCurrentQuestion(String roomId) {
        return (String) redis.opsForHash().get(roomKey(roomId), "currentQuestion");
    }

    @Override
    public void setCurrentQuestion(String roomId, String questionId) {
        redis.opsForHash().put(roomKey(roomId), "currentQuestion", questionId);
        redis.expire(roomKey(roomId), ROOM_TTL);
    }

    // -------------------------
    // ANSWERS (STRICT)
    // -------------------------

    @Override
    public boolean submitAnswer(
            String roomId,
            String questionId,
            String playerId,
            int option
    ) {
        // 🚫 HARD RULE: only allow during QUESTION_OPEN
        if (getRoomStatus(roomId) != RoomStatus.QUESTION_OPEN) {
            return false;
        }

        Boolean success = redis.opsForHash()
                .putIfAbsent(
                        answersKey(roomId, questionId),
                        playerId,
                        String.valueOf(option)
                );

        refreshTtl(roomId, playerId);
        return Boolean.TRUE.equals(success);
    }

    // -------------------------
    // TTL
    // -------------------------

    private void refreshTtl(String roomId, String playerId) {
        redis.expire(roomKey(roomId), ROOM_TTL);
        redis.expire(playersKey(roomId), ROOM_TTL);
        redis.expire(playerKey(roomId, playerId), ROOM_TTL);
    }

    @Override
    public boolean reconnectPlayer(String roomId, String playerId) {

        if (!hasPlayer(roomId, playerId)) {
            return false;
        }

        redis.opsForHash().put(
                playerKey(roomId, playerId),
                "connected",
                "true"
        );

        refreshTtl(roomId, playerId);
        return true;
    }

    @Override
    public void markDisconnected(String roomId, String playerId) {

        redis.opsForHash().put(
                playerKey(roomId, playerId),
                "connected",
                "false"
        );

        refreshTtl(roomId, playerId);
    }

}
