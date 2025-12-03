package com.telxira.smsportal.meta.outbound.meta.messenger.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
public class SendMessengerAndInstagramTextMessageRequest extends MessengerAndInstagramMessageBody {
    private final Message message;

    @Builder
    public SendMessengerAndInstagramTextMessageRequest(String recipientId, String text) {
        super(recipientId);
        this.message = new Message(text);
    }

    @Getter
    @AllArgsConstructor
    public static class Message {
        private String text;
    }
}
