package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import static com.telxira.smsportal.meta.core.model.message.MessageType.VIDEO;

@Getter
public class SendVideoMessageRequest extends SendMessageRequest {

    private final Video video;

    @Builder
    public SendVideoMessageRequest(String to, String videoId, String link, String caption) {
        super(to, VIDEO);
        this.video = new Video(videoId, link, caption);
    }

    @Getter
    @AllArgsConstructor
    public static class Video {
        private String id;
        private String link;
        private String caption;
    }
}
