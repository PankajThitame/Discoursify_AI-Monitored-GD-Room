package org.cdac.controllers;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * WHY:
 * This controller provides a secured test endpoint to verify JWT authentication.
 *
 * LINKED WHERE:
 * - Protected by: SecurityConfig + JwtAuthFilter
 * - Called from: Postman or frontend for auth testing
 *
 * WHAT IF:
 * - If not present:
 *   You cannot easily verify whether JWT security is working correctly.
 *
 * REAL WORLD MAPPING:
 * This is like a "Security Checkpoint" that only allows entry
 * if you show a valid access badge (JWT).
 */
@RestController
@RequestMapping("/api/test")
public class TestController {

    /**
     * WHY:
     * Returns a simple response to confirm successful authentication.
     *
     * LINKED WHERE:
     * - Accessible only when a valid JWT is sent in the request header
 *
     * WHAT IF:
     * - If this fails:
     *   JWT validation or security configuration is broken.
     *
     * REAL WORLD MAPPING:
     * This is like a guard saying,
     * "Your badge is valid, you may enter."
     */
    @GetMapping
    public Map<String, String> test() {
        return Map.of("status", "JWT is working!");
    }
}
