package com.telxira.smsportal.meta.outbound.meta.whatsapp.model.request;

import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaLocationMessage;
import com.telxira.smsportal.meta.core.require.SendWhatsAppMessageRequestBuilder;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessageRequest;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SendLocationMessageRequest;
import org.springframework.stereotype.Service;

@Service
public class SendLocationMessageRequestBuilder implements SendWhatsAppMessageRequestBuilder {

    @Override
    public WhatsAppMessageRequest buildRequest(MetaMessage message) {
        MetaLocationMessage location = (MetaLocationMessage) message;
        MetaPhoneNumber phoneNumber = message.phoneNumber();

        return WhatsAppMessageRequest.builder()
                .accessToken(phoneNumber.account().accessToken())
                .fromPhoneNumberId(phoneNumber.source())
                .message(SendLocationMessageRequest.builder()
                        .to(message.destination())
                        .latitude(location.latitude())
                        .longitude(location.longitude())
                        .name(location.name())
                        .address(location.address())
                        .build())
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaLocationMessage;
    }
}
