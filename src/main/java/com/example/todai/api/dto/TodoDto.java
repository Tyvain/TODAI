package com.example.todai.api.dto;

import com.example.todai.data.Todo;
import java.time.LocalDateTime;

public record TodoDto(
        Long id,
        String text,
        boolean completed,
        LocalDateTime createdAt
) {
    public static TodoDto of(Todo t) {
        return new TodoDto(t.getId(), t.getText(), t.isCompleted(), t.getCreatedAt());
    }
}