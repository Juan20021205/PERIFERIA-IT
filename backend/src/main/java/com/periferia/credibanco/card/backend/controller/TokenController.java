package com.periferia.credibanco.card.backend.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.periferia.credibanco.card.backend.security.jwt.JwtTokenProvider;

@RestController
@RequestMapping("/api/token")
public class TokenController {

    @Autowired
    private JwtTokenProvider jwtProvider;

    @GetMapping("/generate")
    public ResponseEntity<Map<String, String>> getToken() {
        String token = jwtProvider.generateToken("angular-client");
        return ResponseEntity.ok(Map.of("token", token));
    }
}