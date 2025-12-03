package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;

public record SendWhatsAppMessageEvent(
        MetaMessage message
) {
    // empty by design
}
