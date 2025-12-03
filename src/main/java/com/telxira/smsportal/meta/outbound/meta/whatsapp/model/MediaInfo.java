package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import lombok.Builder;


@Builder
public record MediaInfo(
        String messagingProduct,
        String id,
        String url,
        String mimeType,
        String sha256,
        Long fileSize
) {
    // empty by design
}
