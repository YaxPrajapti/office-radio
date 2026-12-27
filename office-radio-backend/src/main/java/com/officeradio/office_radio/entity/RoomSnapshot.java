package com.officeradio.office_radio.entity;

import java.util.List;

/**
 * Snapshot of the room state used to build consistent WebSocket messages.
 * This can be used for websocket apis
 */
public record RoomSnapshot(
        String roomId,
        String hostId,
        long version,
        List<Participant> participants,
        List<QueueItem> queue,
        String currentItemId
) {
    public RoomSnapshot {
        participants = List.copyOf(participants);
        queue = List.copyOf(queue);
    }
}
