package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import com.telxira.smsportal.meta.outbound.meta.model.AuthorizedRequest;
import lombok.Builder;

@Builder
public record WhatsAppMediaRequest(
        String accessToken,
        String url
) implements AuthorizedRequest {
    // empty by design
}
