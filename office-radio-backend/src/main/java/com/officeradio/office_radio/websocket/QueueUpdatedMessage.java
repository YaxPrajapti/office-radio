package com.officeradio.office_radio.websocket;

import com.officeradio.office_radio.dto.queue.QueueItemResponse;

import java.util.List;

public record QueueUpdatedMessage(
        WebSocketMessageType type,
        String roomId,
        long version,
        List<QueueItemResponse> queue
) {

}
