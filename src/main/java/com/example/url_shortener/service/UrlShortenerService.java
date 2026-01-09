package com.example.url_shortener.service;

import com.example.url_shortener.dto.ShortenRequest;
import com.example.url_shortener.dto.ShortenResponse;
import com.example.url_shortener.dto.UrlResponse;
import com.example.url_shortener.model.UrlMapping;
import com.example.url_shortener.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UrlShortenerService {

    private final UrlRepository urlRepository;
    
    @Value("${server.port}")
    private String serverPort;

    // Use a base url config or dynamic construction. For now hardcode or use relative.
    // The sample response shows "http://localhost:8080/r/..."
    
    private static final String ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final int SHORT_CODE_LENGTH = 6;
    private final SecureRandom random = new SecureRandom();

    @Transactional
    public ShortenResponse shorten(ShortenRequest request) {
        String originalUrl = request.getOriginalUrl();
        LocalDateTime requestedValidity = request.getValidity();

        // Check if URL already exists
        Optional<UrlMapping> existing = urlRepository.findByOriginalUrl(originalUrl);
        if (existing.isPresent()) {
            UrlMapping urlMapping = existing.get();
            // If existing, we update the validity to the new one if the new one is later? 
            // Or just return existing?
            // "Never store the same url multiple times" implies reuse.
            // Let's update validity if the new request wants a longer validity or simply overwrite it.
            // But if we overwrite, we might extend it for previous users too. Usually acceptable.
            // Requirement 6b: "Never store the same url multiple times". 
            // I will return the existing one, but update expiry if the new request is "fresher" or just update it to new validity.
            // Let's update validity to be sure.
            if (urlMapping.getExpiresAt().isBefore(requestedValidity)) {
                 urlMapping.setExpiresAt(requestedValidity);
                 urlRepository.save(urlMapping);
            }
            return buildShortenResponse(urlMapping);
        }

        String shortCode = generateUniqueShortCode();
        
        UrlMapping newMapping = UrlMapping.builder()
                .originalUrl(originalUrl)
                .shortCode(shortCode)
                .expiresAt(requestedValidity)
                .build();
        
        urlRepository.save(newMapping);
        
        return buildShortenResponse(newMapping);
    }

    public UrlResponse getOriginalUrl(String shortCode) {
        UrlMapping urlMapping = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new RuntimeException("URL not found")); // 404 behavior handled by controller usually

        if (urlMapping.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("URL expired");
        }

        return UrlResponse.builder()
                .originalUrl(urlMapping.getOriginalUrl())
                .expiresAt(urlMapping.getExpiresAt())
                .build();
    }

    private String generateUniqueShortCode() {
        String code;
        do {
            code = generateRandomString();
        } while (urlRepository.findByShortCode(code).isPresent());
        return code;
    }

    private String generateRandomString() {
        StringBuilder sb = new StringBuilder(SHORT_CODE_LENGTH);
        for (int i = 0; i < SHORT_CODE_LENGTH; i++) {
            sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }

    private ShortenResponse buildShortenResponse(UrlMapping mapping) {
        // Construct full short URL. Assuming localhost for now as per requirements example.
        // ideally getting base url from request context.
        String baseUrl = "http://localhost:" + serverPort; 
        return ShortenResponse.builder()
                .shortUrl(baseUrl + "/r/" + mapping.getShortCode())
                .originalUrl(mapping.getOriginalUrl())
                .expiresAt(mapping.getExpiresAt())
                .build();
    }
}
