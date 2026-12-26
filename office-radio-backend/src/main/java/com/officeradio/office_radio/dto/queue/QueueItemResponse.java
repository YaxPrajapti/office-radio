package com.officeradio.office_radio.dto.queue;

import com.officeradio.office_radio.dto.room.participant.ParticipantResponse;

import java.time.Instant;

public record QueueItemResponse(
        String id,
        String youtubeUrl,
        ParticipantResponse addedBy,
        int position,
        boolean isCurrent,
        Instant addedAt
) {
}
