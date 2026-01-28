package org.cdac.controllers;

import java.util.Map;

import org.cdac.authentication.RegisterRequest;
import org.cdac.dto.LoginRequest;
import org.cdac.services.AuthService;
import org.cdac.services.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.jsonwebtoken.Claims;

/**
 * WHY:
 * This controller exposes REST APIs for user authentication and token validation.
 *
 * LINKED WHERE:
 * - Uses: AuthService (business logic)
 * - Uses: JwtService (token validation)
 * - Called by: Frontend / Postman
 *
 * WHAT IF:
 * - If not present:
 *   Users cannot register, log in, or validate tokens.
 *
 * REAL WORLD MAPPING:
 * This is like a "Security Counter" where users register,
 * log in, and get their access badge checked.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    /**
     * WHY:
     * Handles business logic for registration and login.
     *
     * LINKED WHERE:
     * - Calls AuthService methods
     *
     * REAL WORLD MAPPING:
     * This is like the staff behind the security desk.
     */
    private final AuthService service;

    /**
     * WHY:
     * Used to validate JWT tokens sent by clients.
     *
     * LINKED WHERE:
     * - Calls JwtService.validate()
     *
     * REAL WORLD MAPPING:
     * This is like the badge scanner at the gate.
     */
    private final JwtService jwt;

    /**
     * WHY:
     * Constructor injection ensures required services
     * are available when this controller starts.
     *
     * REAL WORLD MAPPING:
     * This is like assigning staff before opening the counter.
     */
    public AuthController(AuthService service, JwtService jwt) {
        this.service = service;
        this.jwt = jwt;
    }

    /**
     * WHY:
     * Registers a new user in the system.
     *
     * LINKED WHERE:
     * - Calls AuthService.register()
     *
     * REAL WORLD MAPPING:
     * This is like creating a new ID card.
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        service.register(req);
        return ResponseEntity.ok(Map.of("message", "User registered"));
    }

    /**
     * WHY:
     * Authenticates user and returns a JWT token.
     *
     * LINKED WHERE:
     * - Calls AuthService.login()
     *
     * REAL WORLD MAPPING:
     * This is like issuing an access badge after identity check.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        log.info("Login attempt for {}", req.getEmail());
        return ResponseEntity.ok(Map.of("token", service.login(req)));
    }

    /**
     * WHY:
     * Validates a JWT token and returns user details from it.
     *
     * LINKED WHERE:
     * - Uses JwtService.validate()
     * - Used by other services or API Gateway
     *
     * REAL WORLD MAPPING:
     * This is like scanning a badge to confirm it's still valid.
     */
    @GetMapping("/validate")
    public ResponseEntity<?> validate(@RequestHeader("Authorization") String auth) {
        String token = auth.substring(7);
        Claims claims = jwt.validate(token);

        return ResponseEntity.ok(Map.of(
                "userId", claims.getSubject(),
                "role", claims.get("role"),
                "valid", true
        ));
    }
}