package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;

public record MarkMessageAsReadEvent(
        MetaMessageStatus status
) {
    // empty by design
}
