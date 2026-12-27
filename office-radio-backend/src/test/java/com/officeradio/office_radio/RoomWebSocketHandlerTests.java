package com.officeradio.office_radio;

import com.officeradio.office_radio.common.SystemConstants;
import com.officeradio.office_radio.entity.Participant;
import com.officeradio.office_radio.entity.Room;
import com.officeradio.office_radio.repository.RoomRepository;
import com.officeradio.office_radio.websocket.RoomWebSocketHandler;
import com.officeradio.office_radio.websocket.RoomWebSocketHub;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RoomWebSocketHandlerTests {

    private static final String ROOM_ID = "R101";
    private static final String SESSION_KEY = SystemConstants.SESSION_PARTICIPANT_KEY + ":" + ROOM_ID;

    @Test
    void validSubscribeMessageSubscribesSessionToRoom() throws Exception {
        Participant host = new Participant("p-host", "Rahul");
        Room room = new Room(ROOM_ID, host);
        RoomRepository repository = mock(RoomRepository.class);
        RoomWebSocketHub hub = mock(RoomWebSocketHub.class);
        WebSocketSession session = sessionWithParticipant(host.id());
        TestableRoomWebSocketHandler handler = handler(repository, hub);

        when(repository.findById(ROOM_ID)).thenReturn(Optional.of(room));

        handler.dispatch(session, new TextMessage(
                "{\"type\":\"SUBSCRIBE_ROOM\",\"roomId\":\"R101\"}"
        ));

        verify(hub).subscribe(session, room);
        verify(session, never()).close(any(CloseStatus.class));
    }

    @Test
    void unknownRoomClosesConnectionWithPolicyViolation() throws Exception {
        RoomRepository repository = mock(RoomRepository.class);
        RoomWebSocketHub hub = mock(RoomWebSocketHub.class);
        WebSocketSession session = sessionWithParticipant("p-host");
        TestableRoomWebSocketHandler handler = handler(repository, hub);

        when(repository.findById(ROOM_ID)).thenReturn(Optional.empty());

        handler.dispatch(session, subscribeMessage());

        assertCloseStatus(session, 1008, "Invalid room subscription");
        verify(hub, never()).subscribe(any(), any());
    }

    @Test
    void sessionWithoutParticipantForRoomClosesConnectionWithPolicyViolation() throws Exception {
        Participant host = new Participant("p-host", "Rahul");
        Room room = new Room(ROOM_ID, host);
        RoomRepository repository = mock(RoomRepository.class);
        RoomWebSocketHub hub = mock(RoomWebSocketHub.class);
        WebSocketSession session = sessionWithParticipant(null);
        TestableRoomWebSocketHandler handler = handler(repository, hub);

        when(repository.findById(ROOM_ID)).thenReturn(Optional.of(room));

        handler.dispatch(session, subscribeMessage());

        assertCloseStatus(session, 1008, "Invalid room subscription");
        verify(hub, never()).subscribe(any(), any());
    }

    @Test
    void nonSubscribeMessageClosesConnectionWithProtocolError() throws Exception {
        RoomRepository repository = mock(RoomRepository.class);
        RoomWebSocketHub hub = mock(RoomWebSocketHub.class);
        WebSocketSession session = sessionWithParticipant("p-host");
        TestableRoomWebSocketHandler handler = handler(repository, hub);

        handler.dispatch(session, new TextMessage(
                "{\"type\":\"ROOM_SNAPSHOT\",\"roomId\":\"R101\"}"
        ));

        assertCloseStatus(session, 1002, "Invalid WebSocket message");
        verify(repository, never()).findById(any());
        verify(hub, never()).subscribe(any(), any());
    }

    @Test
    void subscribeMessageWithoutRoomIdClosesConnectionWithProtocolError() throws Exception {
        RoomRepository repository = mock(RoomRepository.class);
        RoomWebSocketHub hub = mock(RoomWebSocketHub.class);
        WebSocketSession session = sessionWithParticipant("p-host");
        TestableRoomWebSocketHandler handler = handler(repository, hub);

        handler.dispatch(session, new TextMessage("{\"type\":\"SUBSCRIBE_ROOM\"}"));

        assertCloseStatus(session, 1002, "Invalid WebSocket message");
        verify(repository, never()).findById(any());
        verify(hub, never()).subscribe(any(), any());
    }

    private TestableRoomWebSocketHandler handler(
            RoomRepository repository,
            RoomWebSocketHub hub
    ) {
        return new TestableRoomWebSocketHandler(new ObjectMapper(), repository, hub);
    }

    private WebSocketSession sessionWithParticipant(String participantId) {
        WebSocketSession session = mock(WebSocketSession.class);
        Map<String, Object> attributes = new HashMap<>();
        if (participantId != null) {
            attributes.put(SESSION_KEY, participantId);
        }
        when(session.getAttributes()).thenReturn(attributes);
        when(session.isOpen()).thenReturn(true);
        return session;
    }

    private TextMessage subscribeMessage() {
        return new TextMessage("{\"type\":\"SUBSCRIBE_ROOM\",\"roomId\":\"R101\"}");
    }

    private void assertCloseStatus(
            WebSocketSession session,
            int expectedCode,
            String expectedReason
    ) throws Exception {
        ArgumentCaptor<CloseStatus> captor = ArgumentCaptor.forClass(CloseStatus.class);
        verify(session).close(captor.capture());

        assertThat(captor.getValue().getCode()).isEqualTo(expectedCode);
        assertThat(captor.getValue().getReason()).isEqualTo(expectedReason);
    }

    private static class TestableRoomWebSocketHandler extends RoomWebSocketHandler {

        private TestableRoomWebSocketHandler(
                ObjectMapper objectMapper,
                RoomRepository roomRepository,
                RoomWebSocketHub hub
        ) {
            super(objectMapper, roomRepository, hub);
        }

        private void dispatch(WebSocketSession session, TextMessage message) throws Exception {
            handleTextMessage(session, message);
        }
    }
}
