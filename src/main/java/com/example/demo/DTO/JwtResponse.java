package com.example.demo.DTO;

import lombok.Data;

@Data
public class JwtResponse {
    private final String token;
    private final long expirationMs;
}
