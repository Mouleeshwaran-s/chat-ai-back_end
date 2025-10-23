package com.ai.v1.chatAI.security;

import com.ai.v1.chatAI.DAO.UserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.logging.Logger;

@Component
public class JwtTokenProvider {

    private static final Logger LOGGER = Logger.getLogger(JwtTokenProvider.class.getName());

    // Token validity period (e.g., 3 minute = 30 * 60 * 1000;
    private static final long JWT_EXPIRATION_MS = 1_800_000; //30min
//    private static final long JWT_EXPIRATION_MS = 60_000; //1min


    // Encoded secret key for signing the token
    private String encodedSecretKey = "";

    /**
     * Initializes the secret key after bean creation.
     * Uses HmacSHA256 algorithm and stores a Base64-encoded key.
     */
    @PostConstruct
    public void init() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance("HmacSHA256");
            SecretKey secretKey = keyGen.generateKey();
            this.encodedSecretKey = Base64.getEncoder().encodeToString(secretKey.getEncoded());
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Failed to initialize JWT secret key", e);
        }
    }

    /**
     * Generates a JWT token with username and roles.
     *
     * @param username the username (used as subject)
     * @param roles    list of user roles
     * @return a signed JWT token
     */
    public String generateToken(String username, List<UserRole> roles) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + JWT_EXPIRATION_MS);

        return Jwts.builder()
                .subject(username)
                .claim("roles", roles)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Extracts the username (subject) from the JWT token.
     *
     * @param token the JWT token
     * @return the username
     */
    public String getUsername(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    /**
     * Validates the given JWT token.
     *
     * @param token the JWT token
     * @return true if valid, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException e) {
            LOGGER.warning("Invalid JWT token: " + e.getMessage());
            return false;
        }
    }

    /**
     * Returns the secret key used for HMAC-SHA signing.
     *
     * @return the SecretKey instance
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(encodedSecretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
