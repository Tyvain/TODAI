package com.example.todai.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record CreateTodoRequest(
        @Schema(description = "Todo text", example = "Buy milk")
        @NotBlank String text
) {}