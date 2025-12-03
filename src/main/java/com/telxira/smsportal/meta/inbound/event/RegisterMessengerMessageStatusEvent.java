package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.outbound.meta.messenger.model.WatermarkBasedMessageStatusData;

public record RegisterMessengerMessageStatusEvent(
        WatermarkBasedMessageStatusData status
) {
    // empty by design
}
