package com.microservice.authentcation_service.utils;

import com.microservice.authentcation_service.models.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component // Important: Mark it as a Spring Bean
public class JwtUtil {

    private final RSAPublicKey rsaPublicKey;
    private final RSAPrivateKey rsaPrivateKey;

    JwtUtil(RSAPrivateKey rsaPrivateKey, RSAPublicKey rsaPublicKey) {
        this.rsaPrivateKey = rsaPrivateKey;
        this.rsaPublicKey = rsaPublicKey;
    }


    @Value("${jwt.expiration}")
    private long expiration; // Value in milliseconds (e.g., 86400000 for 24 hours)

    // --- Token Generation Methods ---

    public String generateToken(String email) {
        // Use an empty map for claims if you don't need custom data
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, email);
    }

    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject) // The email is usually the subject
                .setIssuedAt(new Date(System.currentTimeMillis()))
                // Set the expiration date
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                // Sign the token with the secret key and algorithm
                .signWith(rsaPrivateKey, SignatureAlgorithm.RS256)
                .compact();
    }

    // --- Token Validation & Extraction Methods ---

    // Extracts the email (subject) from the token
    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Checks if the token is valid for the given user and is not expired
    public Boolean validateToken(String token, User userDetails) {
        final String email = extractEmail(token);
        return (email.equals(userDetails.getEmail()) && !isTokenExpired(token));
    }

    // Checks if the token's expiration date is before the current date
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // Extracts the expiration date from the token
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // Generic method to extract any claim (Expiration, Subject, IssuedAt, etc.)
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // Parses the token and retrieves all claims (payload data)
    private Claims extractAllClaims(String token) {
        return Jwts
                .parser()
                .setSigningKey(rsaPublicKey) // Use the secret key for verification
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // --- Key Management ---

    // Converts the base64-encoded secret string into a usable Key object

}