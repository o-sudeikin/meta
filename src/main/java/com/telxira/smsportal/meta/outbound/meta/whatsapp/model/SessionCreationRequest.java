package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import lombok.Builder;


@Builder
public record SessionCreationRequest(
        String appId,
        long fileLength,
        String fileType
) {
    // empty by design
}
