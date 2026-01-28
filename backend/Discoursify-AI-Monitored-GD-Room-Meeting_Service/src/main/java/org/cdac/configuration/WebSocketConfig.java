package org.cdac.configuration;

import java.util.Map;

import org.cdac.controller.SignalController;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.HandshakeInterceptor;

import jakarta.servlet.http.HttpServletRequest;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final SignalController signalController;
    private final SecurityConfig securityConfig;

    public WebSocketConfig(SignalController signalController,
                           SecurityConfig securityConfig) {
        this.signalController = signalController;
        this.securityConfig = securityConfig;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {

        HandshakeInterceptor interceptor = new HandshakeInterceptor() {

            @Override
            public boolean beforeHandshake(
                    ServerHttpRequest request,
                    ServerHttpResponse response,
                    WebSocketHandler wsHandler,
                    Map<String, Object> attributes) throws Exception {

                HttpServletRequest servletRequest =
                        ((ServletServerHttpRequest) request).getServletRequest();

                // Extract params
                String roomId = servletRequest.getParameter("roomId");
                String token = servletRequest.getParameter("token");

                // Store roomId
                attributes.put("roomId", roomId);

                System.out.println("🔐 WS HANDSHAKE roomId=" + roomId);
                System.out.println("🔐 WS HANDSHAKE token=" + (token != null));

                // Validate JWT
                return securityConfig.jwtHandshakeInterceptor()
                        .beforeHandshake(request, response, wsHandler, attributes);
            }

            @Override
            public void afterHandshake(
                    ServerHttpRequest request,
                    ServerHttpResponse response,
                    WebSocketHandler wsHandler,
                    Exception exception) {
            }
        };

        registry.addHandler(signalController, "/ws")
                .addInterceptors(interceptor)
                .setAllowedOrigins("*");
    }
}
