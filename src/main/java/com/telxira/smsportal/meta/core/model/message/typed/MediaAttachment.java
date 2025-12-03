package com.telxira.smsportal.meta.core.model.message.typed;

import com.telxira.smsportal.meta.inbound.rest.model.MediaAttachmentType;
import lombok.Builder;

import java.util.UUID;

@Builder
public record MediaAttachment(
        UUID id,
        MediaAttachmentType type,
        String title,
        String originUrl,
        String link,
        String mimeType,
        Long fileSize
) {
    // empty by design
}
