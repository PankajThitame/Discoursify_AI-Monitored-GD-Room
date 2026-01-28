package org.cdac.kafka;

import org.cdac.controller.SignalController;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class MeetingConsumer {

    private final SignalController signalController;

    public MeetingConsumer(SignalController signalController) {
        this.signalController = signalController;
    }

    @KafkaListener(topics = KafkaTopics.MEETING_EVENTS, groupId = "discoursify-group")
    public void listen(String message) {
        System.out.println("🔥 KAFKA RECEIVED: " + message);

        // Push into WebSocket
        signalController.broadcast(message);
    }
}