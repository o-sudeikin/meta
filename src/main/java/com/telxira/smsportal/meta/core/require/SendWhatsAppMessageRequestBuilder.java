package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessageRequest;

public interface SendWhatsAppMessageRequestBuilder {

    WhatsAppMessageRequest buildRequest(MetaMessage message);

    boolean accept(MetaMessage message);
}
