package com.telxira.smsportal.meta.outbound.meta.messenger.model;

import lombok.Getter;

@Getter
public class MarkMessengerMessageAsReadRequest extends MessengerAndInstagramMessageBody {

    private static final String MARK_SEEN_SENDER_ACTION = "mark_seen";

    private final String senderAction;

    public MarkMessengerMessageAsReadRequest(String recipientId) {
        super(recipientId);
        this.senderAction = MARK_SEEN_SENDER_ACTION;
    }
}
