package com.example.url_shortener.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(RuntimeException ex) {
        Map<String, String> error = new HashMap<>();
        String message = ex.getMessage();
        
        if ("URL expired".equals(message)) {
            error.put("error", "url expired");
            // Requirement says "for expired url, it must show 'url expired' instead of 404".
            // It doesn't specify status code, but implies it should be handled gracefully.
            // 400 Bad Request or 410 Gone is appropriate. User said "instead of 404". 
            // I'll return 410 Gone if possible, or just 200/400 with message. 
            // "Show 'url expired' instead of 404" -> visually or status? 
            // Usually 410 is technically correct, but maybe they just want the JSON response to say it.
            return ResponseEntity.status(HttpStatus.GONE).body(error);
        } else if ("URL not found".equals(message)) {
            error.put("error", "URL not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        error.put("error", message);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> 
            errors.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }
}
