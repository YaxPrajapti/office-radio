package com.officeradio.office_radio.websocket;

import com.officeradio.office_radio.dto.room.participant.ParticipantResponse;
import com.officeradio.office_radio.dto.queue.QueueItemResponse;

import java.util.List;

public record RoomSnapshotMessage(
        WebSocketMessageType type,
        String roomId,
        String hostId,
        long version,
        List<ParticipantResponse> participants,
        List<QueueItemResponse> queue
) {
}
