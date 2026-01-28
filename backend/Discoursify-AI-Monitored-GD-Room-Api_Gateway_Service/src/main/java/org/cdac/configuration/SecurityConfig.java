//package org.cdac.configuration;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
//import org.springframework.security.config.web.server.ServerHttpSecurity;
//import org.springframework.security.web.server.SecurityWebFilterChain;
//
//@Configuration
//@EnableWebFluxSecurity
//public class SecurityConfig {
//
//    @Bean
//    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
//
//        return http
//            .csrf(ServerHttpSecurity.CsrfSpec::disable)
//
//            .authorizeExchange(exchange -> exchange
//                .pathMatchers(
//                    "/",
//                    "/index.html",
//                    "/favicon.ico",
//                    "/api/auth/**",
//                    "/actuator/**",
//                    "/eureka/**",
//                    "/webjars/**",
//                    "/swagger-ui/**",
//                    "/v3/api-docs/**"
//                ).permitAll()
//                .anyExchange().authenticated()
//            )
//
//            .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
//            .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
//
//            .build();
//    }
//}