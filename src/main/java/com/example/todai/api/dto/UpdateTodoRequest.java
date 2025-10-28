package com.example.todai.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record UpdateTodoRequest(
        @Schema(description = "Updated todo text", example = "Buy milk and bread")
        String text,

        @Schema(description = "Whether the todo is completed", example = "true")
        Boolean completed
) {}