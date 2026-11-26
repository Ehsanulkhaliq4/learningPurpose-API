package com.exam.examserver.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtils {

    private static final long ACCESS_TOKEN_MS = 1000L * 60 * 60 * 10;
    private static final long RESET_TOKEN_MS = 1000L * 60 * 10;
    private static final String RESET_PURPOSE = "password-reset";

    private String SECRET_KEY = "examportalsjghsgljkfkgshjgjfsfksfjjfjjksfjjsgjhgjg";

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
        return Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token).getBody();
    }

    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("purpose", "access");
        return createToken(claims, userDetails.getUsername(), ACCESS_TOKEN_MS);
    }

    /** Short-lived, single-purpose token issued only after a correct OTP. */
    public String generatePasswordResetToken(String email) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("purpose", RESET_PURPOSE);
        return createToken(claims, email, RESET_TOKEN_MS);
    }

    public boolean isValidPasswordResetToken(String token, String email) {
        if (token == null || token.isBlank() || email == null || email.isBlank()) {
            return false;
        }
        try {
            String purpose = extractClaim(token, claims -> claims.get("purpose", String.class));
            return RESET_PURPOSE.equals(purpose)
                    && email.equalsIgnoreCase(extractUsername(token))
                    && !isTokenExpired(token);
        } catch (Exception ex) {
            return false;
        }
    }

    private String createToken(Map<String, Object> claims, String subject, long expirationMs) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
}
