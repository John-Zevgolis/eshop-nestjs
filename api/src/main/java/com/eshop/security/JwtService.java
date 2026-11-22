package com.eshop.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

public class JwtService {

    public record JwtUser(long userId, String username) {}

    private static final String ISSUER = "my-eshop-api";
    private static final long EXPIRATION_HOURS = 24;

    private final Algorithm algorithm;
    private final JWTVerifier verifier;

    public JwtService() {
        String secret = System.getenv("JWT_SECRET");
        if (secret == null || secret.isBlank()) {
            secret = "dev-only-change-me-in-production-secret-key";
        }
        this.algorithm = Algorithm.HMAC256(secret);
        this.verifier = JWT.require(this.algorithm)
                .withIssuer(ISSUER)
                .build();
    }

    public String generateToken(long userId, String username) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuer(ISSUER)
                .withSubject(String.valueOf(userId))
                .withClaim("username", username)
                .withIssuedAt(now)
                .withExpiresAt(now.plus(EXPIRATION_HOURS, ChronoUnit.HOURS))
                .sign(algorithm);
    }

    public Optional<JwtUser> verifyToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        try {
            DecodedJWT jwt = verifier.verify(token);
            long userId = Long.parseLong(jwt.getSubject());
            String username = jwt.getClaim("username").asString();
            if (username == null) {
                return Optional.empty();
            }
            return Optional.of(new JwtUser(userId, username));
        } catch (JWTVerificationException | NumberFormatException e) {
            return Optional.empty();
        }
    }
}