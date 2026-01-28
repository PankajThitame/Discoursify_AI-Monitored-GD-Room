package org.cdac.securty;

import java.net.URI;
import java.util.Map;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class JwtHandshakeInterceptor implements HandshakeInterceptor {

    @Override
    public boolean beforeHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes) {

        try {
            URI uri = request.getURI();
            String query = uri.getQuery();

            // Extract query params if present (optional - roomId/userId come from JOIN message)
            if (query != null && !query.isEmpty()) {
                for (String pair : query.split("&")) {
                    String[] kv = pair.split("=");
                    if (kv.length == 2) {
                        attributes.put(kv[0], kv[1]);
                    }
                }
                log.info("WS handshake with query params: user={} room={}",
                        attributes.get("userId"),
                        attributes.get("roomId"));
            } else {
                log.info("WS handshake accepted (no query params - will extract from JOIN message)");
            }

            return true;

        } catch (Exception e) {
            log.error("WS handshake failed", e);
            return false;
        }
    }

    @Override
    public void afterHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Exception exception) {
    }
}
