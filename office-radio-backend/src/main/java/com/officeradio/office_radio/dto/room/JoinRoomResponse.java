package com.officeradio.office_radio.dto.room;

import com.officeradio.office_radio.dto.room.participant.ParticipantResponse;

import java.util.List;

public record JoinRoomResponse(
        String roomId,
        String hostId,
        ParticipantResponse currentParticipant,
        List<ParticipantResponse> participants
) {
}
