package com.telxira.smsportal.meta.outbound.meta.whatsapp.model.request;

import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaImageMessage;
import com.telxira.smsportal.meta.core.require.SendWhatsAppMessageRequestBuilder;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessageRequest;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SendImageMessageRequest;
import org.springframework.stereotype.Service;

@Service
public class SendImageMessageRequestBuilder implements SendWhatsAppMessageRequestBuilder {

    @Override
    public WhatsAppMessageRequest buildRequest(MetaMessage message) {
        MetaImageMessage image = (MetaImageMessage) message;
        MetaPhoneNumber phoneNumber = message.phoneNumber();
        return WhatsAppMessageRequest.builder()
                .accessToken(phoneNumber.account().accessToken())
                .fromPhoneNumberId(phoneNumber.source())
                .message(SendImageMessageRequest.builder()
                        .to(message.destination())
                        .imgId(image.mediaId())
                        .caption(image.caption())
                        .link(image.link())
                        .build())
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaImageMessage;
    }
}
