package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;
import com.telxira.smsportal.meta.outbound.meta.model.MessageResponse;

public record MarkMessageAsReadResponseEvent(
        MetaMessageStatus status,
        MessageResponse response
) {
    // empty by design
}
