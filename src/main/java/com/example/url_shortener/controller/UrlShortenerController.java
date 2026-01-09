package com.example.url_shortener.controller;

import com.example.url_shortener.dto.ShortenRequest;
import com.example.url_shortener.dto.ShortenResponse;
import com.example.url_shortener.dto.UrlResponse;
import com.example.url_shortener.service.UrlShortenerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class UrlShortenerController {

    private final UrlShortenerService urlShortenerService;

    @PostMapping("/api/shorten")
    public ResponseEntity<ShortenResponse> shortenUrl(@Valid @RequestBody ShortenRequest request) {
        ShortenResponse response = urlShortenerService.shorten(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/r/{shortCode}")
    public ResponseEntity<UrlResponse> getOriginalUrl(@PathVariable String shortCode) {
        UrlResponse response = urlShortenerService.getOriginalUrl(shortCode);
        return ResponseEntity.ok(response);
    }
}
