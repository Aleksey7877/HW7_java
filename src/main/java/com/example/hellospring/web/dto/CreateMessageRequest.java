package com.example.hellospring.web.dto;

public record CreateMessageRequest(
        String content,
        String username
) {
}
