package com.telxira.smsportal.meta.expose;

import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.MessageTemplateRegistrationRequest;
import jakarta.validation.Valid;

public record WhatsAppTemplateCreateData(String businessAccountId, @Valid MessageTemplateRegistrationRequest message) {
    //empty by design
}
