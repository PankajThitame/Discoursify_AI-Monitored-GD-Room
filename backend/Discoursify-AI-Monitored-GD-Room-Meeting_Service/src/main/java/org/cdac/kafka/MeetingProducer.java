package org.cdac.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class MeetingProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public MeetingProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendUserJoined(String roomId, String user) {
        String payload = """
        {
          "type": "USER_JOINED",
          "roomId": "%s",
          "user": "%s"
        }
        """.formatted(roomId, user);

        kafkaTemplate.send(KafkaTopics.MEETING_EVENTS, roomId, payload);
    }


}