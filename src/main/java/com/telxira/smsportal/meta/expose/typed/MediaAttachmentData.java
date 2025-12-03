package com.telxira.smsportal.meta.expose.typed;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.telxira.smsportal.meta.core.model.message.typed.MediaAttachment;
import lombok.Builder;

import java.util.List;

import static org.apache.commons.collections4.CollectionUtils.emptyIfNull;

@Builder
public record MediaAttachmentData(
        @JsonProperty("mediaUrl")
        String link,

        String caption,

        String filename
) {
    public static MediaAttachmentData from(MediaAttachment attachment) {
        return MediaAttachmentData.builder()
                .link(attachment.link())
                .build();
    }

    public static List<MediaAttachmentData> from(List<MediaAttachment> attachments) {
        return emptyIfNull(attachments).stream().map(MediaAttachmentData::from).toList();
    }
}
