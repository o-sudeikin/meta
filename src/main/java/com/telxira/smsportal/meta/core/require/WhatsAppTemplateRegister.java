package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.WhatsAppTemplate;
import com.telxira.smsportal.meta.expose.WhatsAppTemplateCreateData;
import com.telxira.smsportal.meta.expose.WhatsAppTemplateUpdateData;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.DeleteTemplateResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.MessageTemplateResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SendTemplateResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.UpdateTemplateResponse;
import reactor.core.publisher.Mono;

public interface WhatsAppTemplateRegister {

    Mono<MessageTemplateResponse> get(MetaAccount account, String afterCursor);

    Mono<SendTemplateResponse> create(WhatsAppTemplate template, WhatsAppTemplateCreateData templateInputData);

    Mono<UpdateTemplateResponse> update(WhatsAppTemplate template, WhatsAppTemplateUpdateData templateUpdate);

    Mono<DeleteTemplateResponse> delete(WhatsAppTemplate template);

    Mono<MessageTemplateResponse> get(MetaAccount account);

}
