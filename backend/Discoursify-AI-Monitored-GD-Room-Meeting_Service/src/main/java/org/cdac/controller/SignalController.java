package org.cdac.controller;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class SignalController extends TextWebSocketHandler {

    private final Set<WebSocketSession> sessions =
            ConcurrentHashMap.newKeySet();
    
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);

        System.out.println("🟢 WS CONNECTED: " + session.getId());
        System.out.println("🧩 ROOM ID: " + session.getAttributes().get("roomId"));
    }


    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
        System.out.println("🔴 WS DISCONNECTED: " + session.getId());
    }

    // Called by Kafka Consumer
    public void broadcast(String message) {
        try {
            JsonNode json = mapper.readTree(message);
            String msgRoomId = json.get("roomId").asText();

            TextMessage wsMessage = new TextMessage(message);

            sessions.forEach(session -> {
                try {
                    String sessionRoom =
                            (String) session.getAttributes().get("roomId");

                    if (session.isOpen() && msgRoomId.equals(sessionRoom)) {
                        session.sendMessage(wsMessage);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
