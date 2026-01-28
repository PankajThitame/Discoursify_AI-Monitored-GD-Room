package org.cdac.configurations;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.RequiredArgsConstructor;

/**
 * WHY:
 * This class defines the security rules for the entire application.
 *
 * LINKED WHERE:
 * - Registers: JwtAuthFilter
 * - Applies to: All incoming HTTP requests
 *
 * WHAT IF:
 * - If missing:
 *   Spring will use default login/security behavior instead of JWT.
 *
 * REAL WORLD MAPPING:
 * This is like setting the security policy for the whole building.
 */
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

	private final JwtAuthFilter jwtAuthFilter;

	/**
	 * WHY:
	 * Configures how requests are secured and filtered.
	 *
	 * LINKED WHERE:
	 * - Uses: JwtAuthFilter
	 * - Applies rules to all API endpoints
	 *
	 * REAL WORLD MAPPING:
	 * This is like defining who can enter which rooms in a building.
	 */
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
	    return http
	        .csrf(csrf -> csrf.disable())

	        // Disable default login mechanisms
	        .httpBasic(basic -> basic.disable())
	        .formLogin(form -> form.disable())

	        .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)

	        .authorizeHttpRequests(auth -> auth
	        	    // Allow actuator health (direct + via gateway)
	        	    .requestMatchers(
	        	        "/actuator/**"
	        	    ).permitAll()

	        	    // Public auth endpoints
	        	    .requestMatchers("/api/auth/**").permitAll()

	        	    // Everything else secured
	        	    .anyRequest().authenticated()
	        	)

	        .sessionManagement(session ->
	            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
	        )
	        .build();
	}


    /**
     * WHY:
     * Encrypts passwords before storing them in the database.
     *
     * LINKED WHERE:
     * - Used in AuthService
     *
     * REAL WORLD MAPPING:
     * This is like locking passwords in a secure vault.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * WHY:
     * Provides authentication manager for Spring Security.
     *
     * LINKED WHERE:
     * - Used internally by security framework
     *
     * REAL WORLD MAPPING:
     * This is like the main authority
     * that coordinates all security checks.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config
    ) throws Exception {
        return config.getAuthenticationManager();
    }
}