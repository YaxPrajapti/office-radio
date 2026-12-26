package com.officeradio.office_radio.websocket;

import com.officeradio.office_radio.dto.room.participant.ParticipantResponse;
import com.officeradio.office_radio.entity.Participant;
import com.officeradio.office_radio.entity.Room;
import com.officeradio.office_radio.entity.RoomSnapshot;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RoomWebSocketHub {

    private final ObjectMapper objectMapper;
    private final Map<String, Set<WebSocketSession>> roomSessions =
            new ConcurrentHashMap<>();
    private final Map<String, String> sessionRooms = new ConcurrentHashMap<>();

    public RoomWebSocketHub(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void subscribe(WebSocketSession session, Room room) throws Exception {
        String previousRoomId = sessionRooms.put(session.getId(), room.getId());
        if (previousRoomId != null && !previousRoomId.equals(room.getId())) {
            removeFromRoom(session, previousRoomId);
        }

        roomSessions
                .computeIfAbsent(room.getId(), ignored -> ConcurrentHashMap.newKeySet())
                .add(session);

        sendSnapshot(session, room.snapshot());
    }

    public void broadcast(Room room) {
        Set<WebSocketSession> sessions = roomSessions.get(room.getId());
        if (sessions == null || sessions.isEmpty()) {
            return;
        }

        String payload;
        try {
            payload = objectMapper.writeValueAsString(toMessage(room.snapshot()));
        } catch (Exception exception) {
            return;
        }

        TextMessage message = new TextMessage(payload);
        for (WebSocketSession session : sessions) {
            send(session, message);
        }
    }

    public void remove(WebSocketSession session) {
        String roomId = sessionRooms.remove(session.getId());
        if (roomId != null) {
            removeFromRoom(session, roomId);
        }
    }

    private void sendSnapshot(WebSocketSession session, RoomSnapshot snapshot) throws Exception {
        String payload = objectMapper.writeValueAsString(toMessage(snapshot));
        send(session, new TextMessage(payload));
    }

    private void send(WebSocketSession session, TextMessage message) {
        if (!session.isOpen()) {
            remove(session);
            return;
        }

        synchronized (session) {
            try {
                session.sendMessage(message);
            } catch (Exception exception) {
                remove(session);
            }
        }
    }

    private void removeFromRoom(WebSocketSession session, String roomId) {
        Set<WebSocketSession> sessions = roomSessions.get(roomId);
        if (sessions == null) {
            return;
        }

        sessions.remove(session);
        if (sessions.isEmpty()) {
            roomSessions.remove(roomId, sessions);
        }
    }

    private RoomSnapshotMessage toMessage(RoomSnapshot snapshot) {
        List<ParticipantResponse> participants = snapshot.participants().stream()
                .map(this::toParticipantResponse)
                .toList();

        return new RoomSnapshotMessage(
                WebSocketMessageType.ROOM_SNAPSHOT,
                snapshot.roomId(),
                snapshot.hostId(),
                snapshot.version(),
                participants
        );
    }

    private ParticipantResponse toParticipantResponse(Participant participant) {
        return new ParticipantResponse(participant.id(), participant.displayName());
    }
}
