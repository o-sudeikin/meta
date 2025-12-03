package com.telxira.smsportal.meta.outbound.meta.messenger.model.request;

import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaDocumentMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaImageMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaMediaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaVideoMessage;
import com.telxira.smsportal.meta.core.require.SendMessengerOrInstagramMessageRequestBuilder;
import com.telxira.smsportal.meta.inbound.rest.model.MediaAttachmentType;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerMessageRequest;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.SendMessengerAndInstagramAttachmentMessageRequest;

import static com.telxira.smsportal.meta.inbound.rest.model.MediaAttachmentType.*;


public class SendMessengerOrInstagramMediaMessageRequestBuilder implements SendMessengerOrInstagramMessageRequestBuilder {

    @Override
    public MessengerMessageRequest buildRequest(MetaMessage message) {
        MetaMediaMessage mediaMessage = (MetaMediaMessage) message;
        MetaPhoneNumber phoneNumber = message.phoneNumber();
        return MessengerMessageRequest.builder()
                .accessToken(phoneNumber.account().accessToken())
                .senderId(phoneNumber.source())
                .message(SendMessengerAndInstagramAttachmentMessageRequest.builder()
                        .recipientId(mediaMessage.destination())
                        .type(resolveType(mediaMessage))
                        .url(mediaMessage.originUrl())
                        .build())
                .build();
    }

    private MediaAttachmentType resolveType(MetaMediaMessage mediaMessage) {
        if (mediaMessage instanceof MetaImageMessage) return IMAGE;
        if (mediaMessage instanceof MetaVideoMessage) return VIDEO;
        if (mediaMessage instanceof MetaDocumentMessage) return FILE;
        throw new IllegalStateException("Unexpected value: " + mediaMessage);
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaMediaMessage;
    }
}
