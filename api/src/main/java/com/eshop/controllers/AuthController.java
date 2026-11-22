package com.eshop.controllers;

import com.eshop.repositories.UserRepository;
import com.eshop.security.JwtService;
import io.javalin.http.Context;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class AuthController {
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthController(UserRepository userRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    public static class SignupRequest {
        public String username;
        public String email;
        public String password;
    }

    public static class LoginRequest {
        public String email;
        public String password;
    }

    public void signup(Context ctx) {
        SignupRequest body = ctx.bodyAsClass(SignupRequest.class);

        String username = body.username != null ? body.username.trim() : "";
        String email = body.email != null ? body.email.trim() : "";
        String password = body.password != null ? body.password : "";

        Map<String, String> errors = new HashMap<>();

        if (username.isEmpty()) {
            errors.put("username", "Username is required.");
        }

        if (email.isEmpty()) {
            errors.put("email", "Email is required.");
        } else if (!EMAIL_PATTERN.matcher(email).matches()) {
            errors.put("email", "Invalid email address.");
        }

        if (password.isEmpty()) {
            errors.put("password", "Password is required.");
        } else if (password.length() < MIN_PASSWORD_LENGTH) {
            errors.put("password", "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }

        if (!errors.isEmpty()) {
            ctx.status(400).json(Map.of(
                "success", false,
                "errors", errors,
                "message", ""
            ));
            return;
        }

        try {
            if (userRepository.findByEmail(email).isPresent()) {
                errors.put("email", "Email is already in use.");
                ctx.status(400).json(Map.of(
                    "success", false,
                    "errors", errors,
                    "message", ""
                ));
                return;
            }

            String hashedPassword = hashPassword(password);
            int userId = userRepository.create(username, email, hashedPassword);
            String token = jwtService.generateToken(userId, username);

            ctx.status(201).json(Map.of(
                "success", true,
                "message", "Registration successful! Redirecting...",
                "redirect", "/catalog",
                "token", token,
                "user", Map.of(
                    "id", userId,
                    "username", username
                )
            ));
        } catch (SQLException e) {
            ctx.status(500).json(Map.of(
                "success", false,
                "errors", Map.of(),
                "message", "Database error."
            ));
        }
    }

    public void login(Context ctx) {
        LoginRequest body = ctx.bodyAsClass(LoginRequest.class);

        String email = body.email != null ? body.email.trim() : "";
        String password = body.password != null ? body.password : "";

        Map<String, String> errors = new HashMap<>();

        if (email.isEmpty()) {
            errors.put("email", "Email is required.");
        } else if (!EMAIL_PATTERN.matcher(email).matches()) {
            errors.put("email", "Invalid email address.");
        }

        if (password.isEmpty()) {
            errors.put("password", "Password is required.");
        }

        if (!errors.isEmpty()) {
            ctx.status(400).json(Map.of(
                "success", false,
                "errors", errors,
                "message", ""
            ));
            return;
        }

        try {
            var userOpt = userRepository.findByEmail(email);
            if (userOpt.isEmpty() || !verifyPassword(password, userOpt.get().getPasswordHash())) {
                ctx.status(401).json(Map.of(
                    "success", false,
                    "errors", Map.of(),
                    "message", "Invalid email or password."
                ));
                return;
            }

            var user = userOpt.get();
            String token = jwtService.generateToken(user.getId(), user.getUsername());

            ctx.status(200).json(Map.of(
                "success", true,
                "message", "Login successful! Redirecting...",
                "redirect", "/catalog",
                "token", token,
                "user", Map.of(
                    "id", user.getId(),
                    "username", user.getUsername()
                )
            ));
        } catch (SQLException e) {
            ctx.status(500).json(Map.of(
                "success", false,
                "errors", Map.of(),
                "message", "Database error."
            ));
        }
    }

    private String hashPassword(String password) {
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);

            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] hashed = md.digest(password.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private boolean verifyPassword(String rawPassword, String storedHash) {
        if (storedHash == null || !storedHash.contains(":")) {
            return false;
        }
        String[] parts = storedHash.split(":", 2);
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[1]);

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] actualHash = md.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            return MessageDigest.isEqual(actualHash, expectedHash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}