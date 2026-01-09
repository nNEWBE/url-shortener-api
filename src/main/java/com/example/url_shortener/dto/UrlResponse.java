package com.example.url_shortener.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UrlResponse {
    private String originalUrl;
    private LocalDateTime expiresAt;
}
