package com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model;

import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header.Header;
import lombok.Builder;

@Builder
public record Interactive(
        InteractiveType type,
        Action action,
        Header header,
        Body body,
        Footer footer
) {
    // empty by design
}
