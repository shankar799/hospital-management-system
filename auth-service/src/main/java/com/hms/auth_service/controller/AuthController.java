package com.hms.auth_service.controller;

import com.hms.auth_service.config.JwtUtil;
import com.hms.auth_service.dto.JwtResponse;
import com.hms.auth_service.dto.LoginRequest;
import com.hms.auth_service.dto.RegisterRequest;
import com.hms.auth_service.service.AuthService;
import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService service;
    private final JwtUtil jwtUtil;

    public AuthController(AuthService service, JwtUtil jwtUtil){
        this.service = service; this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req){
        service.register(req);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest req){
        JwtResponse resp = service.login(req);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/validate")
    public ResponseEntity<Map<String,Object>> validate(@RequestHeader("Authorization") String auth){
        String token = (auth != null && auth.startsWith("Bearer ")) ? auth.substring(7) : null;
        if (token == null) return ResponseEntity.badRequest().build();
        Claims claims = jwtUtil.parseClaims(token);
        return ResponseEntity.ok(Map.of(
                "username", claims.getSubject(),
                "roles", claims.get("roles")
        ));
    }
}
