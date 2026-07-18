package com.cafe.cafe_management_system.util;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
@SuppressWarnings("deprecation")
@Component
public class JwtUtil {
	 	@Value("${app.jwt.secret}")
	    private String jwtSecret;
	 
	    @Value("${app.jwt.expiration-ms}")
	    private long jwtExpirationMs;
	 
	    private Key getSigningKey() {
	        // app.jwt.secret must be at least 32 characters (256 bits) for HS256.
	        byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
	        return Keys.hmacShaKeyFor(keyBytes);
	    }
	 
	    public String generateToken(UserDetails userDetails) {
	        return Jwts.builder()
	                .setSubject(userDetails.getUsername())
	                .setIssuedAt(new Date())
	                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
	                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
	                .compact();
	    }
	 
	    public String extractUsername(String token) {
	        return extractClaim(token, Claims::getSubject);
	    }
	 
	    public Date extractExpiration(String token) {
	        return extractClaim(token, Claims::getExpiration);
	    }
	 
	    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
	        final Claims claims = extractAllClaims(token);
	        return claimsResolver.apply(claims);
	    }
	 
	    private Claims extractAllClaims(String token) {

	        return Jwts.parser()
	                .verifyWith((SecretKey) getSigningKey())
	                .build()
	                .parseSignedClaims(token)
	                .getPayload();
	    }
	 
	    public boolean isTokenExpired(String token) {
	        return extractExpiration(token).before(new Date());
	    }
	 
	    public boolean validateToken(String token, UserDetails userDetails) {
	        final String username = extractUsername(token);
	        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
	    }
}
