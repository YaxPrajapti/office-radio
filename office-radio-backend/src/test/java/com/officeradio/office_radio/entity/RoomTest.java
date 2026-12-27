package com.officeradio.office_radio.entity;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class RoomTest {

    @Test
    void snapshotContainsParticipantsQueueAndCurrentItem() {
        Participant host = new Participant("p-host", "Rahul");
        Room room = new Room("R101", host);
        QueueItem item = new QueueItem(
                "q-1",
                "https://youtube.com/watch?v=abc",
                host.id(),
                host.displayName(),
                Instant.parse("2026-01-01T10:00:00Z")
        );

        room.addQueueItem(item);
        room.getSongQueue().setCurrentItemId(item.id());

        RoomSnapshot snapshot = room.snapshot();

        assertThat(snapshot.roomId()).isEqualTo("R101");
        assertThat(snapshot.hostId()).isEqualTo(host.id());
        assertThat(snapshot.version()).isEqualTo(2L);
        assertThat(snapshot.participants()).containsExactly(host);
        assertThat(snapshot.queue()).containsExactly(item);
        assertThat(snapshot.currentItemId()).isEqualTo(item.id());
    }

    @Test
    void addingQueueItemIncrementsRoomVersionAndPreservesOrder() {
        Room room = new Room("R101", new Participant("p-host", "Rahul"));
        QueueItem first = queueItem("q-1", "https://youtube.com/watch?v=one");
        QueueItem second = queueItem("q-2", "https://youtube.com/watch?v=two");

        room.addQueueItem(first);
        room.addQueueItem(second);

        assertThat(room.getVersion()).isEqualTo(3L);
        assertThat(room.getSongQueue().getItems()).containsExactly(first, second);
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
