package com.Spring.Security.service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;


import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;


//Marks this class as a Spring component (automatically registered as a bean)
@Component
public class JwtService {
	
	
	 // Secret key for signing JWT tokens (should be stored securely)
	public static final String SECRET = "357638792F423F4428472B4B6250655368566D597133743677397A2443264629";

	
	// Extracts the user-name (email) from the JWT token.
     
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    
    
    // Extracts the expiration date from the JWT token.
     

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
    
    
    // Extracts a specific claim from the JWT token.
     
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    
    
     // Parses the JWT token and extracts all claims (payload data).
     

    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
             // Set signing key
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
     
    
    // Checks if the token is expired.
     
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
    
    
     //Validates the token by checking the username and expiration date.
     

    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    
     // Generates a new JWT token for a given username.
     

    public String generateToken(String username){
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, username);
    }

    
     // Creates a JWT token with claims, subject (username), issue date, expiration time, and signature.
     

    private String createToken(Map<String, Object> claims, String username) {
        return Jwts.builder()
        		// Set additional data (currently empty)
                .setClaims(claims)
                
             // Set subject (username)
                .setSubject(username)
                
                // Set issued time
                .setIssuedAt(new Date(System.currentTimeMillis()))
                
             // Set expiration time (1 hour)
                .setExpiration(new Date(System.currentTimeMillis()+1000*60*60))
                
             // Sign with HMAC SHA256 algorithm
                .signWith(getSignKey(), SignatureAlgorithm.HS256).compact();
    }

    
    
      //Decodes the secret key and returns a signing key.
     
    private Key getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET);
        return Keys.hmacShaKeyFor(keyBytes);
    }

}
