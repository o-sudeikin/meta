package com.telxira.smsportal.meta.outbound.meta.whatsapp.model.request;

import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaDocumentMessage;
import com.telxira.smsportal.meta.core.require.SendWhatsAppMessageRequestBuilder;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessageRequest;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SendDocumentMessageRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SendDocumentMessageRequestBuilder implements SendWhatsAppMessageRequestBuilder {

    @Override
    public WhatsAppMessageRequest buildRequest(MetaMessage message) {
        MetaDocumentMessage document = (MetaDocumentMessage) message;
        MetaPhoneNumber phoneNumber = message.phoneNumber();
        return WhatsAppMessageRequest.builder()
                .accessToken(phoneNumber.account().accessToken())
                .fromPhoneNumberId(phoneNumber.source())
                .message(SendDocumentMessageRequest.builder()
                        .to(message.destination())
                        .documentId(document.mediaId())
                        .caption(document.caption())
                        .filename(document.filename())
                        .link(document.link())
                        .build())
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaDocumentMessage;
    }
}
