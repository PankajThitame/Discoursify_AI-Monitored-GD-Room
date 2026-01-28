package org.cdac.filter;

import java.nio.charset.StandardCharsets;

import org.cdac.service.JwtService;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class JwtWebFilter implements GlobalFilter, Ordered {

    private final JwtService jwtService;

    public JwtWebFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String path = exchange.getRequest().getPath().value();
        
        // WebSocket connections: Extract token from query params and forward
        if (path.startsWith("/ws")) {
            // Extract token from query params for WebSocket connections
            String token = exchange.getRequest().getQueryParams().getFirst("token");
            
            // If token exists, validate it (optional - can also validate at realtime service)
            if (token != null && !token.isEmpty()) {
                if (!jwtService.validate(token)) {
                    log.warn("Invalid JWT token in WebSocket connection attempt from {}", 
                            exchange.getRequest().getRemoteAddress());
                    return unauthorized(exchange, "Invalid or expired token");
                }
                log.debug("WebSocket token validated and forwarded for path: {}", path);
                // Forward token as header for realtime service
                exchange = exchange.mutate()
                        .request(builder -> builder.header("X-WebSocket-Token", token))
                        .build();
                log.debug("WebSocket token validated and forwarded for path: {}", path);
            } else {
                log.debug("WebSocket connection without token (may be validated at realtime service)");
            }
            
            // Allow WebSocket upgrade to proceed
            return chain.filter(exchange);
        }
        
        if (path.startsWith("/api/auth")
                || path.startsWith("/actuator")
                || path.startsWith("/eureka")) {
            return chain.filter(exchange);
        }

        String auth = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        if (auth == null || !auth.startsWith("Bearer ")) {
            return unauthorized(exchange, "Missing Authorization header");
        }

        String token = auth.substring(7);

        if (!jwtService.validate(token)) {
            return unauthorized(exchange, "Invalid or expired token");
        }

        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -10; // Run before routing
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] bytes = ("{\"error\":\"" + message + "\"}").getBytes(StandardCharsets.UTF_8);
        return exchange.getResponse()
                .writeWith(Mono.just(exchange.getResponse()
                        .bufferFactory()
                        .wrap(bytes)));
    }
}
