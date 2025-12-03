package com.telxira.smsportal.meta.expose;

import lombok.Builder;

import java.time.Instant;

import static com.telxira.smsportal.meta.expose.StatusType.FAILED;
import static com.telxira.smsportal.meta.expose.StatusType.REJECTED;

@Builder
public record StatusInfo(
        StatusType status,
        String details,
        Instant timestamp
) {
    public static StatusInfo rejected(String reason, Instant rejectedAt) {
        return StatusInfo.builder()
                .status(REJECTED)
                .details(reason)
                .timestamp(rejectedAt)
                .build();
    }

    public static StatusInfo failed(String reason, Instant failedAt) {
        return StatusInfo.builder()
                .status(FAILED)
                .details(reason)
                .timestamp(failedAt)
                .build();
    }
}
