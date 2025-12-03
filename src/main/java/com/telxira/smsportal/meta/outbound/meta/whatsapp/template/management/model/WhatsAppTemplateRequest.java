package com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model;

import com.telxira.smsportal.meta.outbound.meta.model.AuthorizedRequest;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.MessageTemplateRequest;
import lombok.Builder;

@Builder
public record WhatsAppTemplateRequest(
        String accessToken,
        String whatsAppBusinessAccountId,
        MessageTemplateRequest templateRequest
) implements AuthorizedRequest {
    // empty by design
}
