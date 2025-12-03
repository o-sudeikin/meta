package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.MetaMessageStatusData;

public record RegisterWhatsAppMessageStatusEvent(
        MetaMessageStatusData status
) {
    // empty by design
}
