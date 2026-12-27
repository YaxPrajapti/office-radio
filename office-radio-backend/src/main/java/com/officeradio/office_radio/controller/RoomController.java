package com.officeradio.office_radio.controller;

import com.officeradio.office_radio.common.SystemConstants;
import com.officeradio.office_radio.dto.queue.AddQueueItemRequest;
import com.officeradio.office_radio.dto.queue.QueueResponse;
import com.officeradio.office_radio.dto.room.CreateRoomRequest;
import com.officeradio.office_radio.dto.room.CreateRoomResponse;
import com.officeradio.office_radio.dto.room.JoinRoomRequest;
import com.officeradio.office_radio.dto.room.JoinRoomResponse;
import com.officeradio.office_radio.service.RoomService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    @PostMapping
    public ResponseEntity<CreateRoomResponse> createRoom(
            @Valid @RequestBody CreateRoomRequest createRoomRequest,
            HttpServletRequest httpServletRequest) {
        CreateRoomResponse response = roomService.createRoom(createRoomRequest);

        URI location = URI.create("/api/rooms/" + response.roomId());

        // generate or retrieve session
        HttpSession session = httpServletRequest.getSession();
        session.setAttribute(
                SystemConstants.SESSION_PARTICIPANT_KEY + ":" + response.roomId(),
                response.currentParticipant().id()
        );

        return ResponseEntity.created(location).body(response);
    }

    @PostMapping("/{roomId}/join")
    public ResponseEntity<JoinRoomResponse> joinRoom(
            @PathVariable String roomId,
            @Valid @RequestBody JoinRoomRequest joinRoomRequest,
            HttpServletRequest httpServletRequest
    ) {
        JoinRoomResponse response = roomService.joinRoom(
                joinRoomRequest,
                roomId,
                httpServletRequest
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{roomId}/queue")
    public ResponseEntity<QueueResponse> addQueueItem(
            @PathVariable String roomId,
            @Valid @RequestBody AddQueueItemRequest addQueueItemRequest,
            HttpServletRequest httpServletRequest
    ) {
        QueueResponse queueResponse = roomService.addQueueItem(addQueueItemRequest, roomId, httpServletRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(queueResponse);
    }
}
