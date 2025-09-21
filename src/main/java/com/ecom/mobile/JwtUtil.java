package com.ecom.mobile;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import redis.clients.jedis.Jedis;
import java.security.Key;
import java.util.Collections;
import java.util.Date;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

    private static final String SECRET_KEY = "your-very-secret-key-for-signing-jwt";
    private static final Key key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

    // Generate a JWT token
    public String generateToken(String mobileNumber) {
        return Jwts.builder()
                .setSubject(mobileNumber)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10* 24 * 365)) // 10 years
                .signWith(key) // Uses the `Key` object
                .compact();
    }

    // Extract mobile number from the token
    public String extractMobileNumber(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();
    }

    // Validate the JWT token
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

	public Authentication getAuthentication(String token) {
        // Extract the username or subject from the token
        String username = extractMobileNumber(token);

        // Set authorities or roles (assuming a single ROLE_USER for simplicity)
        // Adjust this logic to match your token's claims
        var authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));

        // Create and return an Authentication object
        return new UsernamePasswordAuthenticationToken(username, null, authorities);
    }
}

