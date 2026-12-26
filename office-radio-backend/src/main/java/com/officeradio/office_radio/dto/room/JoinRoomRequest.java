package com.officeradio.office_radio.dto.room;

import jakarta.validation.constraints.NotBlank;

public record JoinRoomRequest(
        @NotBlank(message = "Display name must not be blank.")
        String displayName
) {
}
