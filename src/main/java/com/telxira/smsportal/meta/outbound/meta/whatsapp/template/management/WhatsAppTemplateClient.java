package com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management;

import com.telxira.smsportal.meta.outbound.exception.MetaGeneralException;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppRestClient;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.*;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SendTemplateResponse;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringEscapeUtils;
import org.springframework.http.HttpStatus;
import reactivefeign.publisher.retry.OutOfRetriesException;
import reactor.core.publisher.Mono;


@RequiredArgsConstructor
@Slf4j
public class WhatsAppTemplateClient {

    private final WhatsAppRestClient restClient;

    public Mono<MessageTemplateResponse> getTemplate(WhatsAppTemplateRequest request) {
        return restClient.getMessageTemplates(request.authorization(),
                request.whatsAppBusinessAccountId(),
                request.templateRequest().getCommaSeparatedFields(),
                100,
                request.templateRequest().getAfterCursor());
    }
    public Mono<SendTemplateResponse> registerTemplate(WhatsAppTemplateRegisterRequest request) {
        return restClient.registerTemplate(request.authorization(), request.whatsAppBusinessAccountId(), buildMessageTemplate(request))
                .onErrorResume(throwable -> {
                    Throwable cause = throwable instanceof OutOfRetriesException ? throwable.getCause() : throwable;
                    if (cause instanceof FeignException feignException) {
                        return Mono.error(new MetaGeneralException(StringEscapeUtils.unescapeJava(feignException.contentUTF8()),
                                                                   HttpStatus.valueOf(feignException.status())));
                    }
                    return Mono.error(cause);
                });
    }

    public Mono<UpdateTemplateResponse> updateTemplate(WhatsAppTemplateUpdateRequest request) {
        return restClient.updateTemplate(request.authorization(),
                request.whatsAppMessageTemplateId(),
                request.updateRequest());
    }

    public Mono<DeleteTemplateResponse> deleteTemplate(WhatsAppTemplateDeleteRequest request) {
        return restClient.deleteTemplate(request.authorization(),
                request.whatsAppBusinessAccountId(),
                request.templateName(),
                request.templateId());
    }

    private static MessageTemplateRegistrationRequest buildMessageTemplate(WhatsAppTemplateRegisterRequest request) {
        return MessageTemplateRegistrationRequest.builder()
                .name(request.templateRequest().name())
                .language(request.templateRequest().language())
                .category(request.templateRequest().category())
                .allowCategoryChange(true)
                .components(request.templateRequest().components())
                .build();
    }
}
