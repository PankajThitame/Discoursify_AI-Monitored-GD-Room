package org.cdac.services;

import java.security.Key;
import java.util.Base64;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

/**
 * WHY:
 * This service is responsible for creating and validating JSON Web Tokens (JWT).
 * It acts as the "trust authority" of the system.
 * Any service that trusts this token knows that the user was authenticated
 * by this service.
 *
 * LINKED WHERE:
 * - Called by: AuthService (to generate tokens during login)
 * - Called by: JwtAuthFilter (to validate tokens for every secured request)
 *
 * WHAT IF:
 * - If this service does not exist:
 *   The system would not have a standard way to issue or verify identity,
 *   and every service would need to implement its own authentication logic,
 *   leading to security holes and inconsistency.
 *
 * REAL WORLD MAPPING:
 * This is like a "Government ID Office":
 * - It issues digitally signed ID cards (JWT tokens)
 * - Other departments verify those IDs without calling the person again
 */
@Service
public class JwtService {

    /**
     * WHY:
     * This is the cryptographic key used to sign and verify JWT tokens.
     * It ensures that:
     * - Tokens cannot be tampered with
     * - Only this service can generate valid tokens
     *
     * LINKED WHERE:
     * - Used in generateToken() to sign tokens
     * - Used in validate() to verify token authenticity
     *
     * WHAT IF:
     * - If this key is weak or exposed:
     *   Attackers could forge valid-looking tokens and gain unauthorized access.
     *
     * REAL WORLD MAPPING:
     * This is like the "Official Stamp Seal" of an office.
     * Anyone can see the stamp, but only this office can produce the real one.
     */
    private final Key key;

    /**
     * WHY:
     * This constructor loads the secret key from application configuration
     * and converts it into a cryptographic Key object.
     *
     * LINKED WHERE:
     * - Value comes from: application.yml or environment variable (jwt.secret)
     * - Used internally by JWT library to sign and verify tokens
     *
     * WHAT IF:
     * - If the secret is not Base64 encoded:
     *   The system will fail to start or generate weak keys,
     *   leading to runtime errors or security vulnerabilities.
     *
     * REAL WORLD MAPPING:
     * This is like taking a locked master key from a safe
     * and fitting it into the security system before opening the office.
     */
    public JwtService(@Value("${jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(
        		
            Base64.getDecoder().decode(secret)
        );
    }

    /**
     * WHY:
     * This method generates a signed JWT token for an authenticated user.
     * The token acts as a "digital identity" that the user carries
     * with every request.
     *
     * LINKED WHERE:
     * - Called by: AuthService.login()
     * - Token is sent to frontend and stored (e.g., localStorage)
     * - Token is validated by JwtAuthFilter on every API call
     *
     * WHAT IF:
     * - If this method is not used:
     *   Users would have to log in on every request,
     *   which defeats the purpose of stateless authentication.
     *
     * REAL WORLD MAPPING:
     * This is like issuing a "Visitor Badge" that expires after a day.
     * The user shows this badge at every door instead of re-registering.
     */
    public String generateToken(Long userId, String role) {

        /**
         * WHY:
         * Jwts.builder() creates a token builder that allows you to
         * define what information goes inside the token.
         *
         * LINKED WHERE:
         * - Part of the JJWT library
         *
         * WHAT IF:
         * - If not used:
         *   You would have to manually construct token headers,
         *   payloads, and cryptographic signatures, which is error-prone.
         *
         * REAL WORLD MAPPING:
         * This is like filling out a digital ID form before printing the card.
         */
        return Jwts.builder()

                /**
                 * WHY:
                 * The subject is the primary identity of the token.
                 * Here, it represents the user ID.
                 *
                 * LINKED WHERE:
                 * - Retrieved later in JwtAuthFilter as claims.getSubject()
                 *
                 * WHAT IF:
                 * - If not set:
                 *   Other services would not know which user
                 *   is making the request.
                 *
                 * REAL WORLD MAPPING:
                 * This is like printing the employee ID number
                 * on a company badge.
                 */
                .setSubject(userId.toString())

                /**
                 * WHY:
                 * Custom claim to store user role inside the token.
                 * This allows role-based authorization without
                 * querying the database on every request.
                 *
                 * LINKED WHERE:
                 * - Can be used in Security filters or API Gateway
                 *   for access control
                 *
                 * WHAT IF:
                 * - If not included:
                 *   Every service would need to call the Auth Service
                 *   to check user permissions, increasing network load.
                 *
                 * REAL WORLD MAPPING:
                 * This is like printing "Manager" or "Staff"
                 * on the access badge.
                 */
                .claim("role", role)

                /**
                 * WHY:
                 * Marks the time when the token was created.
                 *
                 * LINKED WHERE:
                 * - Used internally by JWT systems for validation
                 *
                 * WHAT IF:
                 * - If missing:
                 *   You lose auditability and timing checks.
                 *
                 * REAL WORLD MAPPING:
                 * This is like stamping the issue date
                 * on an official ID card.
                 */
                .setIssuedAt(new Date())

                /**
                 * WHY:
                 * Sets token expiration time.
                 * After this time, the token becomes invalid.
                 *
                 * LINKED WHERE:
                 * - Enforced automatically during validate()
                 *
                 * WHAT IF:
                 * - If not set:
                 *   Tokens would never expire, creating a major
                 *   security risk if stolen.
                 *
                 * REAL WORLD MAPPING:
                 * This is like printing an expiry date
                 * on a visitor pass.
                 */
                .setExpiration(new Date(System.currentTimeMillis() + 86400000))

                /**
                 * WHY:
                 * Digitally signs the token using HS256 algorithm.
                 * This prevents tampering with the token contents.
                 *
                 * LINKED WHERE:
                 * - Verified in validate()
                 *
                 * WHAT IF:
                 * - If not signed:
                 *   Anyone could modify the token and gain access.
                 *
                 * REAL WORLD MAPPING:
                 * This is like sealing an envelope
                 * with a tamper-proof wax stamp.
                 */
                .signWith(key, SignatureAlgorithm.HS256)

                /**
                 * WHY:
                 * Converts the built token into a compact string
                 * that can be sent over HTTP headers.
                 *
                 * LINKED WHERE:
                 * - Sent to frontend
                 * - Stored and reused in API calls
                 *
                 * WHAT IF:
                 * - If not compacted:
                 *   The token would remain as a builder object
                 *   and not be transferable.
                 *
                 * REAL WORLD MAPPING:
                 * This is like printing the final ID card
                 * after filling and stamping the form.
                 */
                .compact();
    }

    /**
     * WHY:
     * This method verifies that a JWT token is:
     * - Properly signed
     * - Not expired
     * - Not tampered with
     *
     * LINKED WHERE:
     * - Called by JwtAuthFilter for every secured API request
     *
     * WHAT IF:
     * - If not used:
     *   Anyone could send fake tokens and access secured endpoints.
     *
     * REAL WORLD MAPPING:
     * This is like scanning a badge at a security gate
     * to confirm it is real and still valid.
     */
    public Claims validate(String token) {

        return Jwts.parserBuilder()

                .setAllowedClockSkewSeconds(30)
                .setSigningKey(key)

                .build()

                .parseClaimsJws(token)

                .getBody();
    }
}