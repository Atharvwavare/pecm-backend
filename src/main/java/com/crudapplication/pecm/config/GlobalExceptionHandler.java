package com.crudapplication.pecm.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(RuntimeException ex) {
        Map<String, String> body = new HashMap<>();
        body.put("message", ex.getMessage());

        HttpStatus status = HttpStatus.BAD_REQUEST;
        if (ex.getMessage() != null) {
            String msg = ex.getMessage().toLowerCase();
            if (msg.contains("invalid credentials")) {
                status = HttpStatus.UNAUTHORIZED; // 401
            } else if (msg.contains("already exists") || msg.contains("already in use")) {
                status = HttpStatus.CONFLICT; // 409
            } else if (msg.contains("too many")) {
                status = HttpStatus.TOO_MANY_REQUESTS; // 429
            }
        }

        return ResponseEntity.status(status).body(body);
    }
}