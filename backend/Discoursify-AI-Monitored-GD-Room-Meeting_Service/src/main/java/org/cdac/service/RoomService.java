package org.cdac.service;


import org.cdac.entity.Room;
import org.cdac.repository.RoomRepository;
import org.springframework.stereotype.Service;

@Service
public class RoomService {

    private final RoomRepository repository;

    public RoomService(RoomRepository repository) {
        this.repository = repository;
    }

    public Room validateRoom(String roomId) {
        return repository.findByRoomId(roomId)
                .filter(Room::isActive)
                .orElseThrow(() -> new RuntimeException("Room not found or inactive"));
    }
}
