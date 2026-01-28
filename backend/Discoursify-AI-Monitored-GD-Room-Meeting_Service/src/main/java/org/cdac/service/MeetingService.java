package org.cdac.service;

import java.time.Instant;
import java.util.UUID;

import org.cdac.entity.Room;
import org.cdac.kafka.MeetingProducer;
import org.cdac.repository.RoomRepository;
import org.springframework.stereotype.Service;

@Service
public class MeetingService {

    private final RoomRepository roomRepository;
    private final MeetingProducer meetingProducer;

    public MeetingService(RoomRepository roomRepository,
                          MeetingProducer meetingProducer) {
        this.roomRepository = roomRepository;
        this.meetingProducer = meetingProducer;
    }

    public Room createMeeting(String username) {
        Room room = new Room();
        room.setRoomId(UUID.randomUUID().toString());
        room.setCreatedBy(username);
        room.setCreatedAt(Instant.now());
        room.setActive(true);

        return roomRepository.save(room);
    }

    public Room joinMeeting(String roomId, String username) {
        Room room = roomRepository.findByRoomId(roomId)
                .filter(Room::isActive)
                .orElseThrow(() -> new RuntimeException("Room not found or inactive"));

        // 🔥 SEND EVENT TO KAFKA
        meetingProducer.sendUserJoined(roomId, username);

        return room;
    }
}
