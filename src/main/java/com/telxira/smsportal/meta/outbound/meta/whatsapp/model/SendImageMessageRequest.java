package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import static com.telxira.smsportal.meta.core.model.message.MessageType.IMAGE;

@Getter
public class SendImageMessageRequest extends SendMessageRequest {

    private final Image image;

    @Builder
    public SendImageMessageRequest(String to, String imgId, String link, String caption) {
        super(to, IMAGE);
        this.image = new Image(imgId, link, caption);
    }

    @Getter
    @AllArgsConstructor
    public static class Image {
        private String id;
        private String link;
        private String caption;
    }
}
