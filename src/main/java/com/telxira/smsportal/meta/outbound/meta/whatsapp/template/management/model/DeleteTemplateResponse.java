package com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model;

import lombok.Builder;


@Builder
public record DeleteTemplateResponse(Boolean success) {
    // empty by design
}
