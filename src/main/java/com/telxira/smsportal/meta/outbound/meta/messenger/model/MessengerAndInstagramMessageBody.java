package com.telxira.smsportal.meta.outbound.meta.messenger.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
public abstract class MessengerAndInstagramMessageBody {

    private final Recipient recipient;

    public MessengerAndInstagramMessageBody(String recipientId) {
        this.recipient = new Recipient(recipientId);
    }

    @Getter
    @AllArgsConstructor
    public static class Recipient {
        private String id;
    }

}
