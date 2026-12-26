package com.officeradio.office_radio.repository;

import com.officeradio.office_radio.entity.Room;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class RoomRepository {
    private final Map<String, Room> rooms = new ConcurrentHashMap<>();

    public boolean saveIfAbsent(Room room) {
        return rooms.putIfAbsent(room.getId(), room) == null;

    }

    public Optional<Room> findById(String roomId) {
        return Optional.ofNullable(rooms.getOrDefault(roomId, null));
    }
}
