package com.officeradio.office_radio;

import com.officeradio.office_radio.common.SystemConstants;
import com.officeradio.office_radio.dto.queue.AddQueueItemRequest;
import com.officeradio.office_radio.dto.queue.QueueResponse;
import com.officeradio.office_radio.entity.Participant;
import com.officeradio.office_radio.entity.QueueItem;
import com.officeradio.office_radio.entity.Room;
import com.officeradio.office_radio.entity.RoomSnapshot;
import com.officeradio.office_radio.exception.UnauthorizedException;
import com.officeradio.office_radio.repository.RoomRepository;
import com.officeradio.office_radio.service.impl.RoomServiceImpl;
import com.officeradio.office_radio.websocket.RoomWebSocketHub;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RoomAndQueueTests {

    private static final String ROOM_ID = "R101";

    @Test
    void snapshotContainsParticipantsQueueAndCurrentItem() {
        Participant host = new Participant("p-host", "Rahul");
        Room room = new Room(ROOM_ID, host);
        QueueItem item = queueItem("q-1", "https://youtube.com/watch?v=abc");

        room.addQueueItem(item);
        room.getSongQueue().setCurrentItemId(item.id());

        RoomSnapshot snapshot = room.snapshot();

        assertThat(snapshot.roomId()).isEqualTo(ROOM_ID);
        assertThat(snapshot.hostId()).isEqualTo(host.id());
        assertThat(snapshot.version()).isEqualTo(2L);
        assertThat(snapshot.participants()).containsExactly(host);
        assertThat(snapshot.queue()).containsExactly(item);
        assertThat(snapshot.currentItemId()).isEqualTo(item.id());
    }

    @Test
    void addingQueueItemsIncrementsVersionAndPreservesOrder() {
        Room room = new Room(ROOM_ID, new Participant("p-host", "Rahul"));
        QueueItem first = queueItem("q-1", "https://youtube.com/watch?v=one");
        QueueItem second = queueItem("q-2", "https://youtube.com/watch?v=two");

        room.addQueueItem(first);
        room.addQueueItem(second);

        assertThat(room.getVersion()).isEqualTo(3L);
        assertThat(room.getSongQueue().getItems()).containsExactly(first, second);
    }

    @Test
    void addQueueItemAppendsItemAndBroadcastsUpdatedQueue() {
        Participant host = new Participant("p-host", "Rahul");
        Room room = new Room(ROOM_ID, host);
        RoomRepository repository = mock(RoomRepository.class);
        RoomWebSocketHub hub = mock(RoomWebSocketHub.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);

        when(repository.findById(ROOM_ID)).thenReturn(Optional.of(room));
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute(SystemConstants.SESSION_PARTICIPANT_KEY + ":" + ROOM_ID))
                .thenReturn(host.id());

        RoomServiceImpl service = new RoomServiceImpl(repository, hub);

        QueueResponse response = service.addQueueItem(
                new AddQueueItemRequest("https://youtube.com/watch?v=abc"),
                ROOM_ID,
                request
        );

        assertThat(response.roomId()).isEqualTo(ROOM_ID);
        assertThat(response.version()).isEqualTo(2L);
        assertThat(response.queue()).hasSize(1);
        assertThat(response.queue().getFirst().youtubeUrl())
                .isEqualTo("https://youtube.com/watch?v=abc");
        assertThat(response.queue().getFirst().addedBy().id()).isEqualTo(host.id());
        assertThat(response.queue().getFirst().position()).isEqualTo(1);
        assertThat(response.queue().getFirst().isCurrent()).isFalse();
        assertThat(response.queue().getFirst().addedAt()).isNotNull();
        verify(hub).broadcastQueueUpdated(room, response);
    }

    @Test
    void addQueueItemMarksOnlyTheRoomCurrentItemAsCurrent() {
        Participant host = new Participant("p-host", "Rahul");
        Room room = new Room(ROOM_ID, host);
        QueueItem currentItem = queueItem("q-current", "https://youtube.com/watch?v=current");
        room.addQueueItem(currentItem);
        room.getSongQueue().setCurrentItemId(currentItem.id());

        RoomRepository repository = mock(RoomRepository.class);
        RoomWebSocketHub hub = mock(RoomWebSocketHub.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);
        String sessionKey = SystemConstants.SESSION_PARTICIPANT_KEY + ":" + ROOM_ID;

        when(repository.findById(ROOM_ID)).thenReturn(Optional.of(room));
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute(sessionKey)).thenReturn(host.id());

        QueueResponse response = new RoomServiceImpl(repository, hub).addQueueItem(
                new AddQueueItemRequest("https://youtube.com/watch?v=next"),
                ROOM_ID,
                request
        );

        assertThat(response.queue()).hasSize(2);
        assertThat(response.queue().get(0).isCurrent()).isTrue();
        assertThat(response.queue().get(0).position()).isEqualTo(1);
        assertThat(response.queue().get(1).isCurrent()).isFalse();
        assertThat(response.queue().get(1).position()).isEqualTo(2);
    }

    @Test
    void addQueueItemRejectsRequestWithoutSession() {
        RoomRepository repository = mock(RoomRepository.class);
        RoomWebSocketHub hub = mock(RoomWebSocketHub.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        Room room = new Room(ROOM_ID, new Participant("p-host", "Rahul"));

        when(repository.findById(ROOM_ID)).thenReturn(Optional.of(room));
        when(request.getSession(false)).thenReturn(null);

        RoomServiceImpl service = new RoomServiceImpl(repository, hub);

        assertThatThrownBy(() -> service.addQueueItem(
                new AddQueueItemRequest("https://youtube.com/watch?v=abc"),
                ROOM_ID,
                request
        )).isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void addQueueItemRejectsParticipantNotInRoom() {
        RoomRepository repository = mock(RoomRepository.class);
        RoomWebSocketHub hub = mock(RoomWebSocketHub.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);
        Room room = new Room(ROOM_ID, new Participant("p-host", "Rahul"));
        String sessionKey = SystemConstants.SESSION_PARTICIPANT_KEY + ":" + ROOM_ID;

        when(repository.findById(ROOM_ID)).thenReturn(Optional.of(room));
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute(sessionKey)).thenReturn("unknown-participant");

        RoomServiceImpl service = new RoomServiceImpl(repository, hub);

        assertThatThrownBy(() -> service.addQueueItem(
                new AddQueueItemRequest("https://youtube.com/watch?v=abc"),
                ROOM_ID,
                request
        )).isInstanceOf(UnauthorizedException.class);

        verify(session).removeAttribute(eq(sessionKey));
    }

    private QueueItem queueItem(String id, String youtubeUrl) {
        return new QueueItem(
                id,
                youtubeUrl,
                "p-host",
                "Rahul",
                Instant.parse("2026-01-01T10:00:00Z")
        );
    }
}
