package org.cdac.configuration;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

/**
 * WebSocket Gateway Configuration
 * 
 * CRITICAL: Spring Cloud Gateway requires explicit WebSocket support.
 * The gateway must properly handle HTTP→WebSocket upgrade requests.
 * 
 * This configuration:
 * 1. Routes /ws/** to realtime service with WebSocket upgrade support
 * 2. Preserves query parameters (roomId, token) during upgrade
 * 3. Forwards WebSocket upgrade headers correctly
 * 4. Adds rate limiting per user for abuse prevention
 */
@Configuration
public class WebSocketGatewayConfig {

    /**
     * WebSocket Route Configuration
     * 
     * IMPORTANT: Use http:// (not ws://) for backend URI.
     * Gateway will handle the WebSocket upgrade automatically when:
     * - Request has Upgrade: websocket header
     * - Route has no filters that break WebSocket protocol
     * - Backend service supports WebSocket
     */
	@Bean
	public RouteLocator websocketRoutes(RouteLocatorBuilder builder) {
	    return builder.routes()
	        .route("realtime-ws", r -> r
	            .path("/ws/**")
	            .filters(f -> f
	                // Keep original host + query params
	                .preserveHostHeader()
	            )
	            // IMPORTANT: Use ws:// or lb:ws://, not http://
	            .uri("ws://localhost:8090")
	        )
	        .build();
	}


    /**
     * Rate Limiting Key Resolver
     * Limits WebSocket connections per user (IP-based for now)
     * In production, use JWT userId from query params
     */
    @Bean
    public KeyResolver websocketKeyResolver() {
        return exchange -> {
            // Extract userId from query params if available
            String userId = exchange.getRequest().getQueryParams().getFirst("userId");
            if (userId != null && !userId.isEmpty()) {
                return Mono.just("ws_user_" + userId);
            }
            // Fallback to IP address
            String ip = exchange.getRequest().getRemoteAddress() != null
                    ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                    : "unknown";
            return Mono.just("ws_ip_" + ip);
        };
    }
}
