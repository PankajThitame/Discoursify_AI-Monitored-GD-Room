package org.cdac.configurations;

import java.util.Collections;

import org.cdac.services.JwtService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * WHY:
 * This filter intercepts every HTTP request to check for a valid JWT token.
 *
 * LINKED WHERE:
 * - Registered in: SecurityConfig filter chain
 * - Uses: JwtService to validate tokens
 *
 * WHAT IF:
 * - If not present:
 *   Secured endpoints can be accessed without authentication.
 *
 * REAL WORLD MAPPING:
 * This is like a security guard checking badges at every door.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    /**
     * WHY:
     * Used to validate and extract data from JWT tokens.
     *
     * LINKED WHERE:
     * - Called inside doFilterInternal()
     *
     * REAL WORLD MAPPING:
     * This is like a badge scanner device.
     */
    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    /**
     * WHY:
     * Runs once per request to authenticate the user before
     * the controller is called.
     *
     * LINKED WHERE:
     * - Executed by Spring Security filter chain
     *
     * WHAT IF:
     * - If this fails:
     *   Request is rejected with 401 Unauthorized.
     *
     * REAL WORLD MAPPING:
     * This is like stopping a person at the gate
     * before allowing them inside.
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain
    ) {
        try {
            /**
             * WHY:
             * Reads the Authorization header from the request.
             *
             * REAL WORLD MAPPING:
             * This is like asking for an ID badge.
             */
            String authHeader = request.getHeader("Authorization");

            /**
             * WHY:
             * Checks if the token is present and properly formatted.
             *
             * REAL WORLD MAPPING:
             * This is like checking if the badge looks official.
             */
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);

                /**
                 * WHY:
                 * Validates the token and extracts user details.
                 *
                 * REAL WORLD MAPPING:
                 * This is like scanning the badge.
                 */
                Claims claims = jwtService.validate(token);

                /**
                 * WHY:
                 * Creates an authentication object for Spring Security.
                 *
                 * LINKED WHERE:
                 * - Stored in SecurityContextHolder
                 *
                 * REAL WORLD MAPPING:
                 * This is like registering the visitor in the entry log.
                 */
                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(
                                claims.getSubject(),
                                null,
                                Collections.emptyList()
                        );

                /**
                 * WHY:
                 * Attaches request details for auditing and tracking.
                 *
                 * REAL WORLD MAPPING:
                 * This is like noting the entry time and gate number.
                 */
                auth.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                /**
                 * WHY:
                 * Stores authentication in security context so
                 * controllers know the user is authenticated.
                 *
                 * REAL WORLD MAPPING:
                 * This is like stamping the visitor as "verified".
                 */
                SecurityContextHolder.getContext().setAuthentication(auth);
            }

            /**
             * WHY:
             * Passes the request to the next filter or controller.
             *
             * REAL WORLD MAPPING:
             * This is like opening the gate after verification.
             */
            chain.doFilter(request, response);
        } catch (Exception e) {
            /**
             * WHY:
             * Rejects the request if token validation fails.
             *
             * REAL WORLD MAPPING:
             * This is like denying entry for an invalid badge.
             */
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        }
    }
}
