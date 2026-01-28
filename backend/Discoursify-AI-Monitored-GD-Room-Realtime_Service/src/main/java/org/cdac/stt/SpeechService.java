package org.cdac.stt;

import org.springframework.stereotype.Service;
import org.springframework.web.socket.WebSocketSession;

@Service
public class SpeechService {

    public void processAudio(Object payload, String roomId, String userId, WebSocketSession session) {
        // Phase 1: Log
        System.out.println("Audio chunk received for room " + roomId);

        // Phase 2 (PRODUCTION):
        // Send to Whisper / Google STT
        // Save transcript to DB
        // Publish transcript event to Kafka
    }
}
