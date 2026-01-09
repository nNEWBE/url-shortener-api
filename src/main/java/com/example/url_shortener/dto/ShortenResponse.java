package com.example.url_shortener.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ShortenResponse {
    private String shortUrl;
    private String originalUrl;
    private LocalDateTime expiresAt;
}
