package com.telxira.smsportal.meta.outbound.meta.whatsapp.model.request;

import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaVideoMessage;
import com.telxira.smsportal.meta.core.require.SendWhatsAppMessageRequestBuilder;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SendVideoMessageRequest;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessageRequest;
import org.springframework.stereotype.Service;

@Service
public class SendVideoMessageRequestBuilder implements SendWhatsAppMessageRequestBuilder {

    @Override
    public WhatsAppMessageRequest buildRequest(MetaMessage message) {
        MetaVideoMessage video = (MetaVideoMessage) message;
        MetaPhoneNumber phoneNumber = message.phoneNumber();
        return WhatsAppMessageRequest.builder()
                .accessToken(phoneNumber.account().accessToken())
                .fromPhoneNumberId(phoneNumber.source())
                .message(SendVideoMessageRequest.builder()
                        .to(message.destination())
                        .videoId(video.mediaId())
                        .caption(video.caption())
                        .link(video.link())
                        .build())
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaVideoMessage;
    }
}
