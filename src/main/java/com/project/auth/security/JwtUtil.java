package com.project.auth.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {
	
//	@Value("${jwt.secret}")
	private static final String SECERT = "K8vP2mX9qL4nR7tY5wB3cF6hJ1sD0aGz";
	
	private final SecretKey key = Keys.hmacShaKeyFor(SECERT.getBytes(StandardCharsets.UTF_8));
	
	public String generateToken(String username, String role) {
		return Jwts.builder()
				.subject(username)
				.claim("role", role)
				.issuedAt(new Date())
				.expiration(new Date(System.currentTimeMillis() + 3600000))
				.signWith(key)
				.compact();
	}
		private Claims extractAllClaims(String token) {
	        return Jwts.parser()
	                .verifyWith(key) // Signature check karega — agar tampered hai toh exception throw hoga
	                .build()
	                .parseSignedClaims(token)
	                .getPayload();
	    }
		
		public String extractUsername(String token) {
			return extractAllClaims(token).getSubject();
		}
		
		public String extractRole(String token) {
			return extractAllClaims(token).get("role",String.class);
		}
	
		public boolean isTokenValid(String token) {
			try {
				extractAllClaims(token);
				return true;
			}catch (JwtException | IllegalArgumentException e) {
				return false;
			}
		}
	}

