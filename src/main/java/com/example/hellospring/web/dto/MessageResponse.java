package com.example.hellospring.web.dto;

import java.time.LocalDateTime;

public record MessageResponse(
        Long id,
        String content,
        String authorUsername,
        LocalDateTime createdAt
) {
}
