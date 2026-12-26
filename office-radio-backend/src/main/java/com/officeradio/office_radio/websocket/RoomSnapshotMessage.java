package com.officeradio.office_radio.websocket;

import com.officeradio.office_radio.dto.room.participant.ParticipantResponse;

import java.util.List;

public record RoomSnapshotMessage(
        WebSocketMessageType type,
        String roomId,
        String hostId,
        long version,
        List<ParticipantResponse> participants
) {
}
