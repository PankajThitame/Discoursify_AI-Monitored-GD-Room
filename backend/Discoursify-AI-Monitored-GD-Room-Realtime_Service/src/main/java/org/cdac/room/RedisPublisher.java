package org.cdac.room;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RedisPublisher {

	private final StringRedisTemplate redis;

    public void publish(String roomId, String message) {
        redis.convertAndSend("room:" + roomId, message);
    }
}
