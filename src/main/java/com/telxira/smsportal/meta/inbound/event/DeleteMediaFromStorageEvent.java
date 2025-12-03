package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.core.model.message.typed.MetaMediaMessage;

public record DeleteMediaFromStorageEvent(
        MetaMediaMessage message
) {
    // empty by design
}
