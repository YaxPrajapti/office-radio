package com.officeradio.office_radio.service;

import com.officeradio.office_radio.dto.queue.AddQueueItemRequest;
import com.officeradio.office_radio.dto.queue.QueueResponse;
import com.officeradio.office_radio.dto.room.CreateRoomRequest;
import com.officeradio.office_radio.dto.room.CreateRoomResponse;
import com.officeradio.office_radio.dto.room.JoinRoomRequest;
import com.officeradio.office_radio.dto.room.JoinRoomResponse;
import jakarta.servlet.http.HttpServletRequest;

public interface RoomService {
    CreateRoomResponse createRoom(CreateRoomRequest createRoomRequest);

    JoinRoomResponse joinRoom(
            JoinRoomRequest joinRoomRequest,
            String roomId,
            HttpServletRequest request
    );

    QueueResponse addQueueItem(AddQueueItemRequest addQueueItemRequest,
                               String roomId,
                               HttpServletRequest httpServletRequest
    );
}
