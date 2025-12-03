package com.telxira.smsportal.meta.outbound.meta.messenger.model.request;

import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.core.require.SendMessengerOrInstagramMessageRequestBuilder;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerMessageRequest;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.SendMessengerAndInstagramTextMessageRequest;

public class SendMessengerOrInstagramTextMessageRequestBuilder implements SendMessengerOrInstagramMessageRequestBuilder {

    @Override
    public MessengerMessageRequest buildRequest(MetaMessage message) {
        MetaTextMessage text = (MetaTextMessage) message;
        MetaPhoneNumber phoneNumber = message.phoneNumber();
        return MessengerMessageRequest.builder()
                .accessToken(phoneNumber.account().accessToken())
                .senderId(phoneNumber.source())
                .message(SendMessengerAndInstagramTextMessageRequest.builder()
                        .recipientId(text.destination())
                        .text(text.text())
                        .build())
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaTextMessage;
    }
}
