package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.WhatsAppTemplate;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.WhatsAppTemplateRegisterRequest;

public interface RegisterTemplateRequestBuilder {

    WhatsAppTemplateRegisterRequest buildRequest(WhatsAppTemplate template);

    boolean accept(WhatsAppTemplate template);
}
