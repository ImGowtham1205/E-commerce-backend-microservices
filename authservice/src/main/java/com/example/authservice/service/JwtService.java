package com.example.authservice.service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;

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
	
	public String generateToken(String email, String role, long userId, String name) {
		
		Map<String,Object> claim = new HashMap<>();
		claim.put("role", role);
		claim.put("userid", userId);
		claim.put("name", name);
		
		return Jwts.builder()
				.claims()
				.add(claim)
				.subject(email)
				.issuedAt(new Date(System.currentTimeMillis()))
				.expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 30))
				.and()
				.signWith(getKey())
				.compact();
	}
	
	private SecretKey getKey() {
		 return key;
	}
	
	public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }
	
	public String getToken(HttpServletRequest request) {		
		String auth = request.getHeader("Authorization");
		
		if(auth == null || !auth.startsWith("Bearer "))
			return null;
		
		String token = auth.substring(7);
		return token;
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
    
    public boolean validateToken(String token, UserDetails userDetails) {
    	try {
            return extractEmail(token).equals(userDetails.getUsername())
                    && !isTokenExpired(token);
        } catch (JwtException e) {
            return false;
        }
    }
    
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
    
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
     
    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }
    
    public Long extractUserId(String token) {
    	return extractClaim(token, claims -> claims.get("userid",Long.class));
    }
    
    public String extractName(String token) {
    	return extractClaim(token, claims -> claims.get("name", String.class));
    }
    
}