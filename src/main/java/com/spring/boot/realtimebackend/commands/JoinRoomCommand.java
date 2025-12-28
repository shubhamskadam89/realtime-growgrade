package com.spring.boot.realtimebackend.commands;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class JoinRoomCommand {

    @NotBlank
    private String playerId;

    @NotBlank
    private String displayName;
}
