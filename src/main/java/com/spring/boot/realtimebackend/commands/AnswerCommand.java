package com.spring.boot.realtimebackend.commands;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AnswerCommand {

    @NotBlank
    private String playerId;

    @NotBlank
    private String questionId;

    @NotNull
    private Integer selectedOption;

    /**
     * Epoch millis from client (optional, useful for latency calc)
     */
    private Long clientTimestamp;
}
