//package org.cdac.configuration;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.config.http.SessionCreationPolicy;
//
//@Configuration
//public class SecurityConfig {
//
//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//        http
//            // No CSRF needed for WebSocket handshake
//            .csrf(csrf -> csrf.disable())
//
//            // Stateless service
//            .sessionManagement(session ->
//                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
//            )
//
//            // Allow all HTTP requests (JWT handled in WS handshake)
//            .authorizeHttpRequests(auth ->
//                auth.anyRequest().permitAll()
//            )
//
//            // Disable ALL default auth mechanisms
//            .formLogin(form -> form.disable())
//            .httpBasic(basic -> basic.disable());
//
//        return http.build();
//    }
//}
