package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import com.telxira.smsportal.meta.expose.StatusInfo;
import com.telxira.smsportal.meta.expose.StatusType;

import java.time.Instant;

public record TtlExpiredStatusData(String trackingData,
                                   StatusType status,
                                   String details,
                                   Instant timestamp) {
    public StatusInfo info() {
        return StatusInfo.builder()
                .status(status)
                .details(details)
                .timestamp(timestamp)
                .build();
    }
}