package com.officeradio.office_radio.dto.queue;

import jakarta.validation.constraints.NotBlank;

public record AddQueueItemRequest(
        @NotBlank(message = "YouTube URL must not be blank.")
        String youtubeUrl
) {
}
