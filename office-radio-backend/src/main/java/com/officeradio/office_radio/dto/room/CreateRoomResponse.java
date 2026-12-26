package com.officeradio.office_radio.dto.room;

import com.officeradio.office_radio.dto.room.participant.ParticipantResponse;

public record CreateRoomResponse(
        String roomId,
        String inviteUrl,
        String hostId,
        ParticipantResponse currentParticipant
) {
}
