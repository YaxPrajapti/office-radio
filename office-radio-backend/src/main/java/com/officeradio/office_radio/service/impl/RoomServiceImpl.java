package com.officeradio.office_radio.service.impl;

import com.officeradio.office_radio.common.SystemConstants;
import com.officeradio.office_radio.dto.room.CreateRoomRequest;
import com.officeradio.office_radio.dto.room.CreateRoomResponse;
import com.officeradio.office_radio.dto.room.JoinRoomRequest;
import com.officeradio.office_radio.dto.room.JoinRoomResponse;
import com.officeradio.office_radio.dto.room.participant.ParticipantResponse;
import com.officeradio.office_radio.entity.Participant;
import com.officeradio.office_radio.entity.Room;
import com.officeradio.office_radio.exception.ResourceNotFoundException;
import com.officeradio.office_radio.exception.RoomCreationException;
import com.officeradio.office_radio.exception.RoomJoinException;
import com.officeradio.office_radio.repository.RoomRepository;
import com.officeradio.office_radio.service.RoomService;
import com.officeradio.office_radio.websocket.RoomWebSocketHub;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

    private static final int MAX_ID_GENERATION_ATTEMPTS = 3;

    private final RoomRepository roomRepository;
    private final RoomWebSocketHub roomWebSocketHub;

    @Value("${office-radio.base-url}")
    private String baseUrl;

    @Override
    public CreateRoomResponse createRoom(CreateRoomRequest createRoomRequest) {
        Participant host = new Participant(
                UUID.randomUUID().toString(),
                createRoomRequest.displayName()
        );

        Room room = createAndSaveRoom(host);
        String inviteUrl = baseUrl + "/join/" + room.getId();

        return new CreateRoomResponse(
                room.getId(),
                inviteUrl,
                room.getHostId(),
                toParticipantResponse(host)
        );
    }

    @Override
    public JoinRoomResponse joinRoom(
            JoinRoomRequest joinRoomRequest,
            String roomId,
            HttpServletRequest request
    ) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Room does not exist with roomId: " + roomId
                ));

        HttpSession session = request.getSession();
        String sessionKey = sessionKey(roomId);
        Participant participant = findSessionParticipant(room, session, sessionKey)
                .orElse(null);

        if (participant == null) {
            participant = addParticipant(room, joinRoomRequest.displayName());
            try {
                session.setAttribute(sessionKey, participant.id());
            } catch (RuntimeException exception) {
                room.removeParticipant(participant.id());
                throw exception;
            }
            roomWebSocketHub.broadcast(room);
        }

        return toJoinRoomResponse(room, participant);
    }

    private Optional<Participant> findSessionParticipant(
            Room room,
            HttpSession session,
            String sessionKey
    ) {
        Object value = session.getAttribute(sessionKey);
        if (!(value instanceof String participantId)) {
            return Optional.empty();
        }

        Optional<Participant> participant = room.getParticipants().stream()
                .filter(item -> item.id().equals(participantId))
                .findFirst();

        if (participant.isEmpty()) {
            session.removeAttribute(sessionKey);
        }

        return participant;
    }

    private Participant addParticipant(Room room, String displayName) {
        for (int attempt = 0; attempt < MAX_ID_GENERATION_ATTEMPTS; attempt++) {
            Participant participant = new Participant(
                    UUID.randomUUID().toString(),
                    displayName
            );

            if (room.addParticipant(participant)) {
                return participant;
            }
        }

        throw new RoomJoinException(
                "Unable to allocate a unique participant ID after "
                        + MAX_ID_GENERATION_ATTEMPTS + " attempts"
        );
    }

    private JoinRoomResponse toJoinRoomResponse(
            Room room,
            Participant currentParticipant
    ) {
        List<ParticipantResponse> participants = room.getParticipants().stream()
                .map(this::toParticipantResponse)
                .toList();

        return new JoinRoomResponse(
                room.getId(),
                room.getHostId(),
                toParticipantResponse(currentParticipant),
                participants
        );
    }

    private ParticipantResponse toParticipantResponse(Participant participant) {
        return new ParticipantResponse(
                participant.id(),
                participant.displayName()
        );
    }

    private String sessionKey(String roomId) {
        return SystemConstants.SESSION_PARTICIPANT_KEY + ":" + roomId;
    }

    private Room createAndSaveRoom(Participant host) {
        for (int attempt = 0; attempt < MAX_ID_GENERATION_ATTEMPTS; attempt++) {
            Room room = new Room(UUID.randomUUID().toString(), host);
            if (roomRepository.saveIfAbsent(room)) {
                return room;
            }
        }

        throw new RoomCreationException(
                "Unable to allocate a unique room ID after "
                        + MAX_ID_GENERATION_ATTEMPTS + " attempts"
        );
    }
}
