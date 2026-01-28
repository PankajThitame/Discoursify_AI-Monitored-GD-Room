package org.cdac.room;

import lombok.RequiredArgsConstructor;

import java.nio.charset.StandardCharsets;

import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RedisSubscriber implements MessageListener {

    private final RoomRegistry roomRegistry;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        // IMPORTANT: Message#toString() is not the published payload.
        String payload = new String(message.getBody(), StandardCharsets.UTF_8);
        String channel = new String(message.getChannel(), StandardCharsets.UTF_8);
        String roomId = channel.replace("room:", "");

        roomRegistry.broadcastRaw(roomId, payload);
    }
}
