package com.crudapplication.pecm.controller;


import com.crudapplication.pecm.dto.AuthResponse;
import com.crudapplication.pecm.dto.LoginRequest;
import com.crudapplication.pecm.dto.RegisterRequest;
import com.crudapplication.pecm.service.AuthService;
import com.crudapplication.pecm.service.RateLimiterService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RateLimiterService rateLimiterService;

    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest request, jakarta.servlet.http.HttpServletRequest httpRequest) {
        String clientIp = getClientIp(httpRequest);

        if (!rateLimiterService.tryConsume("register:" + clientIp)) {
            throw new RuntimeException("Too many registration attempts. Please try again later.");
        }

        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request, jakarta.servlet.http.HttpServletRequest httpRequest) {
        String clientIp = getClientIp(httpRequest);
        String key = "login:" + clientIp + ":" + request.getEmail().toLowerCase();

        if (!rateLimiterService.tryConsume(key)) {
            throw new RuntimeException("Too many login attempts. Please try again in a few minutes.");
        }

        return authService.login(request);
    }

    private String getClientIp(jakarta.servlet.http.HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
