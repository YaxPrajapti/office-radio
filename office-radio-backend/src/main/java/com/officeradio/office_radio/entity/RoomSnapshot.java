package com.officeradio.office_radio.entity;

import java.util.List;

/**
 * this is snapshot of the internal state of the room with current participants and version.
 * This can be used for websocket apis
 */
public record RoomSnapshot(
        String roomId,
        String hostId,
        long version,
        List<Participant> participants
) {
    public RoomSnapshot {
        participants = List.copyOf(participants);
    }
}
