package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.outbound.meta.model.MessageResponse;

public record SendMessageResponseEvent(
        MetaMessage message,
        MessageResponse response
) {
    // empty by design
}
