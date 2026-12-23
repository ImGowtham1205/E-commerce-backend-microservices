package com.example.product_service.jwt;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

@Service
public class JwtService {
	
	@Value("${jwt.secret}")
	private String secretkey;
	
	private SecretKey key;
	
	@PostConstruct
	public void init() {
	    byte[] decoded = Decoders.BASE64.decode(secretkey);
	    key = Keys.hmacShaKeyFor(decoded);
	}
	
	private SecretKey getKey() {
		 return key;
	}
	
	public String generateToken(String email, String role, String name, long userId) {
		
		Map<String, Object> claims = new HashMap<>();
		claims.put("role", role);
		claims.put("userid", userId);
		claims.put("name", name);
		
		return Jwts.builder()
				.claims(claims)
				.subject(email)
				.issuedAt(new Date(System.currentTimeMillis()))
				.expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 30)) 
				.signWith(getKey())
				.compact();
	}
	
	public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }
		
    private <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
        final Claims claims = extractAllClaims(token);
        return claimResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    
    public boolean validateToken(String token) {
    	try {
    		 return !extractAllClaims(token).getExpiration().before(new java.util.Date());
		} catch (JwtException e) {
			return false; 
		}
    	
    }
    
    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }
    
    public long extractUserId(String token) {
    	return extractClaim(token, claims -> claims.get("userid", Long.class));
    }
    
    public String extractName(String token) {
		return extractClaim(token, claims -> claims.get("name", String.class));
	}
    
}