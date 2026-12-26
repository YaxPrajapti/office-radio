package com.officeradio.office_radio.dto.queue;

import java.util.List;

public record QueueResponse(
        String roomId,
        long version,
        List<QueueItemResponse> queue
) {
}
