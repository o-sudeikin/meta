package com.telxira.smsportal.meta.expose;

import lombok.Builder;

@Builder
public record MessengerImageHistoryDto(
        String mediaUrl
) {
    // empty by design
}
