package org.cdac.room;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class RoomRegistry {

	private final Map<String, Set<WebSocketSession>> rooms = new ConcurrentHashMap<>();

    public void joinRoom(String roomId, WebSocketSession session) {
    	rooms.computeIfAbsent(roomId, k -> ConcurrentHashMap.newKeySet()).add(session);

    }

    public void leaveRoom(String roomId, WebSocketSession session) {
        Set<WebSocketSession> room = rooms.get(roomId);
        if (room != null) {
            room.remove(session);
            if (room.isEmpty()) {
                rooms.remove(roomId);
            }
        }
    }

    public void broadcast(String roomId, WebSocketSession sender, String message) {
        Set<WebSocketSession> roomSessions = rooms.getOrDefault(roomId, Set.of());
        int sentCount = 0;
        for (WebSocketSession session : roomSessions) {
            if (!session.getId().equals(sender.getId()) && session.isOpen()) {
                try {
                    session.sendMessage(new TextMessage(message));
                    sentCount++;
                } catch (Exception e) {
                    log.error("Broadcast failed to session={}", session.getId(), e);
                }
            }
        }
        log.debug("📤 BROADCAST: room={} sent to {} recipients (excluding sender)", roomId, sentCount);
    }


    public void broadcastSystem(String roomId, String message) {
        Set<WebSocketSession> sessions = rooms.get(roomId);
        if (sessions == null) return;

        for (WebSocketSession session : sessions) {
            if (session.isOpen()) {
                sendSafe(session, message);
            }
        }
    }

    // 🔒 Thread-safe sender
    private void sendSafe(WebSocketSession session, String message) {
        synchronized (session) {
            try {
                session.sendMessage(new TextMessage(message));
            } catch (Exception e) {
                log.warn("WS send failed, closing session {}", session.getId(), e);
                try {
                    session.close();
                } catch (Exception ignored) {}
            }
        }
    }


    
    public void broadcastRaw(String roomId, String message) {
        Set<WebSocketSession> room = rooms.get(roomId);
        if (room == null) {
            log.debug("📤 REDIS BROADCAST: room={} has no active sessions", roomId);
            return;
        }

        int sentCount = 0;
        for (WebSocketSession session : room) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(
                        new org.springframework.web.socket.TextMessage(message)
                    );
                    sentCount++;
                } catch (Exception e) {
                    // Don't fail silently; this is how Redis-fanned messages "disappear"
                    log.warn("❌ REDIS BROADCAST FAILED: WS send failed in broadcastRaw, closing session {}", session.getId(), e);
                    try {
                        session.close();
                    } catch (Exception ignored) {}
                }
            }
        }
        log.debug("📤 REDIS BROADCAST: room={} sent to {} recipients", roomId, sentCount);
    }

}
