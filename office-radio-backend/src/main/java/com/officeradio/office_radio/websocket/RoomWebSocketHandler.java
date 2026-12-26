package com.officeradio.office_radio.websocket;

import com.officeradio.office_radio.common.SystemConstants;
import com.officeradio.office_radio.entity.Room;
import com.officeradio.office_radio.repository.RoomRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class RoomWebSocketHandler extends TextWebSocketHandler {

    private static final CloseStatus POLICY_VIOLATION =
            new CloseStatus(1008, "Invalid room subscription");
    private static final CloseStatus PROTOCOL_ERROR =
            new CloseStatus(1002, "Invalid WebSocket message");

    private final ObjectMapper objectMapper;
    private final RoomRepository roomRepository;
    private final RoomWebSocketHub hub;

    public RoomWebSocketHandler(
            ObjectMapper objectMapper,
            RoomRepository roomRepository,
            RoomWebSocketHub hub
    ) {
        this.objectMapper = objectMapper;
        this.roomRepository = roomRepository;
        this.hub = hub;
    }

    @Override
    protected void handleTextMessage(
            WebSocketSession session,
            TextMessage message
    ) throws Exception {
        try {
            JsonNode payload = objectMapper.readTree(message.getPayload());
            String typeValue = payload.path("type").asText("");
            String roomId = payload.path("roomId").asText("");

            WebSocketMessageType type;
            try {
                type = WebSocketMessageType.valueOf(typeValue);
            } catch (IllegalArgumentException exception) {
                close(session, PROTOCOL_ERROR);
                return;
            }

            if (type != WebSocketMessageType.SUBSCRIBE_ROOM || roomId.isBlank()) {
                close(session, PROTOCOL_ERROR);
                return;
            }

            Room room = roomRepository.findById(roomId).orElse(null);
            String participantId = (String) session.getAttributes().get(
                    SystemConstants.SESSION_PARTICIPANT_KEY + ":" + roomId
            );

            if (room == null || participantId == null || !room.hasParticipant(participantId)) {
                close(session, POLICY_VIOLATION);
                return;
            }

            hub.subscribe(session, room);
        } catch (Exception exception) {
            close(session, new CloseStatus(1011, "WebSocket server error"));
        }
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            CloseStatus status
    ) {
        hub.remove(session);
    }

    private void close(WebSocketSession session, CloseStatus status) throws Exception {
        if (session.isOpen()) {
            session.close(status);
        }
    }
}
