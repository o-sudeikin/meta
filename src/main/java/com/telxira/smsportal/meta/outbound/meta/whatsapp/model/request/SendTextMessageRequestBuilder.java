package com.telxira.smsportal.meta.outbound.meta.whatsapp.model.request;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.core.require.SendWhatsAppMessageRequestBuilder;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SendTextMessageRequest;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessageRequest;

public class SendTextMessageRequestBuilder implements SendWhatsAppMessageRequestBuilder {

    @Override
    public WhatsAppMessageRequest buildRequest(MetaMessage message) {
        MetaTextMessage text = (MetaTextMessage) message;
        MetaPhoneNumber phoneNumber = message.phoneNumber();
        return WhatsAppMessageRequest.builder()
                .accessToken(phoneNumber.account().accessToken())
                .fromPhoneNumberId(phoneNumber.source())
                .message(
                        SendTextMessageRequest.builder()
                                .to(message.destination())
                                .message(text.text())
                                .build()
                )
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return ChannelType.WHATSAPP.equals(message.channel()) && message instanceof MetaTextMessage;
    }
}
