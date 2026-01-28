package org.cdac.configurations;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * WHY:
 * This class configures Cross-Origin Resource Sharing (CORS)
 * to allow your frontend to call this backend securely.
 *
 * LINKED WHERE:
 * - Used by: Spring Security / Web layer
 * - Applies to: All API endpoints
 *
 * WHAT IF:
 * - If not configured:
 *   Browser will block frontend requests due to CORS policy.
 *
 * REAL WORLD MAPPING:
 * This is like giving security permission
 * for a specific website to enter the building.
 */
@Configuration
public class CorsConfig {

    /**
     * WHY:
     * Defines which frontend origins, headers, and methods
     * are allowed to access this backend.
     *
     * LINKED WHERE:
     * - Injected into Spring Security filter chain
     *
     * WHAT IF:
     * - If too open:
     *   Any website can call your APIs (security risk).
     * - If too strict:
     *   Frontend won’t work.
     *
     * REAL WORLD MAPPING:
     * This is like setting rules at the gate:
     * who can enter, what they can carry, and what actions they can perform.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        /**
         * WHY:
         * Holds all CORS rules for this application.
         *
         * REAL WORLD MAPPING:
         * This is like a list of visitor permissions.
         */
        CorsConfiguration config = new CorsConfiguration();

        /**
         * WHY:
         * Specifies which frontend URLs are allowed.
         *
         * LINKED WHERE:
         * - Your React app runs on this origin
         *
         * REAL WORLD MAPPING:
         * This is like whitelisting a trusted website.
         */
        // Read allowed origin from system property / environment variable to avoid hardcoding.
        String allowedOrigin = System.getProperty("frontend.origin", System.getenv().getOrDefault("FRONTEND_ORIGIN", "*"));
        config.setAllowedOrigins(List.of(allowedOrigin));

        /**
         * WHY:
         * Allows cookies or auth headers to be sent.
         *
         * REAL WORLD MAPPING:
         * This is like allowing visitors to carry ID badges inside.
         */
        config.setAllowCredentials(true);

        /**
         * WHY:
         * Defines which HTTP methods are allowed.
         *
         * REAL WORLD MAPPING:
         * This is like allowing specific actions:
         * read, create, update, delete.
         */
        config.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "DELETE", "OPTIONS"
        ));

        /**
         * WHY:
         * Allows these headers to be sent from frontend.
         *
         * LINKED WHERE:
         * - "Authorization" is required for JWT
         *
         * REAL WORLD MAPPING:
         * This is like allowing visitors to show their ID card.
         */
        config.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type"
        ));

        /**
         * WHY:
         * Allows frontend to read these headers from responses.
         *
         * REAL WORLD MAPPING:
         * This is like allowing visitors to see their stamped pass.
         */
        config.setExposedHeaders(List.of(
                "Authorization"
        ));

        /**
         * WHY:
         * Applies this configuration to all API paths.
         *
         * REAL WORLD MAPPING:
         * This is like applying the same security rules
         * to every door in the building.
         */
        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }
}