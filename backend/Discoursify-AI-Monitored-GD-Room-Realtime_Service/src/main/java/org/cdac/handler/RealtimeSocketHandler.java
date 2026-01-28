package org.cdac.handler;

import org.cdac.dto.SignalMessage;
import org.cdac.room.RedisPublisher;
import org.cdac.room.RoomRegistry;
import org.cdac.stt.SpeechService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * WebSocket Handler for Realtime Signaling
 * 
 * Handles:
 * - JOIN: User joins a room
 * - OFFER/ANSWER/ICE: WebRTC signaling
 * - CHAT: Text messages
 * - AUDIO: Audio stream for STT processing
 * - PING: Heartbeat/keepalive
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RealtimeSocketHandler extends TextWebSocketHandler {

    private final RoomRegistry roomRegistry;
    private final SpeechService speechService;
    private final RedisPublisher redisPublisher;

    private final ObjectMapper mapper = new ObjectMapper();

    private static final String ATTR_ROOM = "roomId";
    private static final String ATTR_USER = "userId";

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        log.info("WS CONNECTED: session={} remote={}", 
                session.getId(), 
                session.getRemoteAddress());
        // Wait for JOIN frame to establish room membership
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        String raw = message.getPayload();

        if (raw == null || raw.isBlank()) {
            log.warn("❌ DROPPED: Empty WS message from session={}", session.getId());
            return;
        }

        try {
            SignalMessage msg = mapper.readValue(raw, SignalMessage.class);

            if (msg.getType() == null || msg.getType().isEmpty()) {
                log.warn("❌ DROPPED: Missing type field from session={}", session.getId());
                return;
            }

            String roomId = (String) session.getAttributes().get(ATTR_ROOM);
            String userId = (String) session.getAttributes().get(ATTR_USER);

            log.debug("📨 WS MSG RECEIVED: type={} session={} room={} user={}", 
                    msg.getType(), session.getId(), roomId, userId);

            switch (msg.getType()) {
                case "JOIN" -> handleJoin(session, msg);
                case "PING" -> handlePing(session, msg);
                case "AUDIO" -> handleAudio(session, msg);
                default -> handleRelay(session, raw);
            }

        } catch (Exception e) {
            log.error("❌ DROPPED: WS PARSE ERROR from session={} → {}", 
                    session.getId(), e.getMessage(), e);
            
            // Send error response to client
            try {
                sendError(session, "Invalid message format: " + e.getMessage());
            } catch (Exception sendError) {
                log.warn("Failed to send error response", sendError);
            }
        }
    }

    // ---------------- CORE HANDLERS ----------------

    private void handleJoin(WebSocketSession session, SignalMessage msg) {
        var payload = msg.getPayload();

        if (payload == null || !payload.containsKey("roomId") || !payload.containsKey("userId")) {
            log.warn("❌ DROPPED: Invalid JOIN payload from session={} - missing roomId or userId", 
                    session.getId());
            sendError(session, "JOIN message must contain roomId and userId");
            return;
        }

        String roomId = payload.get("roomId").toString().replace("\"", "");
        String userId = payload.get("userId").toString().replace("\"", "");

        // Validate roomId and userId are not empty
        if (roomId == null || roomId.isEmpty() || userId == null || userId.isEmpty()) {
            log.warn("❌ DROPPED: Empty roomId or userId from session={}", session.getId());
            sendError(session, "roomId and userId cannot be empty");
            return;
        }

        session.getAttributes().put(ATTR_ROOM, roomId);
        session.getAttributes().put(ATTR_USER, userId);

        try {
            roomRegistry.joinRoom(roomId, session);
            log.info("✅ USER JOINED: user={} room={} session={}", userId, roomId, session.getId());
            
            // Send acknowledgment
            sendAck(session, "JOINED", roomId);
            
            // Broadcast to other users in room
            broadcastSystem(roomId, "USER_JOINED", userId);
        } catch (Exception e) {
            log.error("❌ Room join failed for user={} room={}", userId, roomId, e);
            sendError(session, "Failed to join room: " + e.getMessage());
        }
    }

    private void handlePing(WebSocketSession session, SignalMessage msg) {
        // Respond to PING with PONG
        try {
            ObjectNode pong = mapper.createObjectNode()
                    .put("type", "PONG")
                    .put("timestamp", System.currentTimeMillis());
            session.sendMessage(new TextMessage(mapper.writeValueAsString(pong)));
        } catch (Exception e) {
            log.warn("Failed to send PONG", e);
        }
    }

    private void handleRelay(WebSocketSession session, String rawMessage) {
        String roomId = (String) session.getAttributes().get(ATTR_ROOM);

        if (roomId == null) {
            log.warn("❌ DROPPED: Signal before JOIN, session={} - client must send JOIN first", 
                    session.getId());
            sendError(session, "Must JOIN room before sending signals");
            return;
        }

        try {
            // Broadcast to other sessions in the same room (excluding sender)
            roomRegistry.broadcast(roomId, session, rawMessage);
        } catch (Exception e) {
            log.error("❌ Broadcast failed for room={} session={}", roomId, session.getId(), e);
        }

        // Also publish to Redis for multi-instance fanout
        try {
            redisPublisher.publish(roomId, rawMessage);
        } catch (Exception e) {
            log.warn("⚠️ Redis publish failed for room={} (non-critical)", roomId, e);
            // Don't fail the request if Redis is down - local broadcast succeeded
        }
    }

    private void handleAudio(WebSocketSession session, SignalMessage msg) {
        String roomId = (String) session.getAttributes().get(ATTR_ROOM);
        String userId = (String) session.getAttributes().get(ATTR_USER);

        if (roomId == null) {
            log.warn("❌ DROPPED: Audio before JOIN, session={} - client must send JOIN first", 
                    session.getId());
            return;
        }

        try {
            speechService.processAudio(msg.getPayload(), roomId, userId, session);
        } catch (Exception e) {
            log.error("❌ Speech service failed for room={} user={}", roomId, userId, e);
            // Don't send error to client - audio processing failures are non-critical
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String roomId = (String) session.getAttributes().get(ATTR_ROOM);
        String userId = (String) session.getAttributes().get(ATTR_USER);

        if (roomId != null) {
            try {
                roomRegistry.leaveRoom(roomId, session);
                log.info("✅ USER LEFT: user={} room={} session={}", userId, roomId, session.getId());
            } catch (Exception e) {
                log.warn("⚠️ Leave room failed for user={} room={}", userId, roomId, e);
            }
            
            // Broadcast USER_LEFT only if user was actually joined
            if (userId != null) {
                broadcastSystem(roomId, "USER_LEFT", userId);
            }
        }

        log.info("WS CLOSED: user={} room={} session={} status={}", 
                userId, roomId, session.getId(), status);
    }

    // ---------------- SYSTEM EVENTS ----------------

    private void broadcastSystem(String roomId, String type, String userId) {
        if (roomId == null || userId == null) {
            log.warn("Cannot broadcast system event: roomId or userId is null");
            return;
        }

        try {
            log.debug("SYSTEM BROADCAST -> room={} type={} user={}", roomId, type, userId);

            ObjectNode payload = mapper.createObjectNode()
                    .put("userId", userId);

            ObjectNode msg = mapper.createObjectNode()
                    .put("type", type)
                    .set("payload", payload);

            String json = mapper.writeValueAsString(msg);

            // Broadcast to local sessions
            roomRegistry.broadcastSystem(roomId, json);
            
            // Also publish to Redis for multi-instance fanout
            try {
                redisPublisher.publish(roomId, json);
            } catch (Exception e) {
                log.warn("Redis publish failed for system broadcast (non-critical)", e);
            }

        } catch (Exception e) {
            log.error("❌ System broadcast failed for room={} type={} user={}", 
                    roomId, type, userId, e);
        }
    }

    // ---------------- HELPER METHODS ----------------

    private void sendAck(WebSocketSession session, String ackType, String roomId) {
        try {
            ObjectNode ack = mapper.createObjectNode()
                    .put("type", "ACK")
                    .put("ackType", ackType)
                    .put("roomId", roomId);
            session.sendMessage(new TextMessage(mapper.writeValueAsString(ack)));
        } catch (Exception e) {
            log.warn("Failed to send ACK", e);
        }
    }

    private void sendError(WebSocketSession session, String errorMessage) {
        try {
            ObjectNode error = mapper.createObjectNode()
                    .put("type", "ERROR")
                    .put("message", errorMessage);
            session.sendMessage(new TextMessage(mapper.writeValueAsString(error)));
        } catch (Exception e) {
            log.warn("Failed to send error message", e);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("❌ Transport error for session={}", session.getId(), exception);
        try {
            session.close(CloseStatus.SERVER_ERROR);
        } catch (Exception e) {
            log.warn("Failed to close session after transport error", e);
        }
    }
}
