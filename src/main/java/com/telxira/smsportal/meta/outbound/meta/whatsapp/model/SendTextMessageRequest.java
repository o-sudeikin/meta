package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import static com.telxira.smsportal.meta.core.model.message.MessageType.TEXT;

@Getter
public class SendTextMessageRequest extends SendMessageRequest {

    private final Text text;

    @Builder
    public SendTextMessageRequest(String to, String message) {
        super(to, TEXT);
        this.text = new Text(message);
    }

    @Getter
    @AllArgsConstructor
    public static class Text {
        private String body;
    }
}
