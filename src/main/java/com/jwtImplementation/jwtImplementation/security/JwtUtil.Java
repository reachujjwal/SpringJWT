package com.example.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    private SecretKey getKey() {

        return Keys.hmacShaKeyFor(
                secret.getBytes()
        );
    }

    public String generateToken(UserDetails userDetails){
        return  Jwts.builder()
                    .subject(userDetails.getUsername())
                    .issuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)) // 1 hour expiration
                    .signWith(getKey())
                    .compact();
    }

    public String extractUsername(String token){
        return  Jwts.parser()
                    .verifyWith(getKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
    }

    public boolean validateToken(String token, UserDetails userDetails){
        try{
            String username = extractUsername(token);
            return username.equals(
                userDetails.getUsername()
            );
        }catch(Exception e){
            return false;
        }
    }
}