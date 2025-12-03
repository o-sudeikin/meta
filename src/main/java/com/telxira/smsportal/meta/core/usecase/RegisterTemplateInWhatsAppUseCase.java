package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.WhatsAppTemplate;
import com.telxira.smsportal.meta.core.require.WhatsAppTemplateRegister;
import com.telxira.smsportal.meta.expose.WhatsAppTemplateCreateData;
import com.telxira.smsportal.meta.expose.WhatsAppTemplateUpdateData;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppRegisterComponentType;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppRegisterTemplateComponent;
import com.telxira.smsportal.meta.expose.typed.template.component.register.WhatsAppRegisterTemplateBodyComponent;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SendTemplateResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.*;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.WhatsAppTemplateClient;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.MessageTemplateRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

@Slf4j
@RequiredArgsConstructor
public class RegisterTemplateInWhatsAppUseCase implements WhatsAppTemplateRegister {

    private final WhatsAppTemplateClient client;

    @Override
    public Mono<MessageTemplateResponse> get(MetaAccount account) {
        TemplateResponse templateResponse = TemplateResponse.builder().build();
        List<String> fieldNames = getFieldNames(templateResponse);
        return client.getTemplate(WhatsAppTemplateRequest.builder()
                .accessToken(account.accessToken())
                .whatsAppBusinessAccountId(account.businessAccountId())
                .templateRequest(MessageTemplateRequest.builder()
                        .fields(fieldNames)
                        .build())
                .build());
    }

    @Override
    public Mono<MessageTemplateResponse> get(MetaAccount account, String afterCursor) {
        TemplateResponse templateResponse = TemplateResponse.builder().build();
        List<String> fieldNames = getFieldNames(templateResponse);
        return client.getTemplate(WhatsAppTemplateRequest.builder()
                .accessToken(account.accessToken())
                .whatsAppBusinessAccountId(account.businessAccountId())
                .templateRequest(MessageTemplateRequest.builder()
                        .fields(fieldNames)
                        .afterCursor(afterCursor)
                        .build())
                .build());
    }

    private static List<String> getFieldNames(TemplateResponse templateResponse) {
        return Arrays.stream(templateResponse.getClass().getDeclaredFields())
                .map(Field::getName)
                .collect(toList());
    }

    @Override
    public Mono<SendTemplateResponse> create(WhatsAppTemplate template, WhatsAppTemplateCreateData templateInputData) {
        return client.registerTemplate(buildWhatsAppTemplateRegisterRequest(template, templateInputData));
    }

    private WhatsAppTemplateRegisterRequest buildWhatsAppTemplateRegisterRequest(WhatsAppTemplate template, WhatsAppTemplateCreateData templateInputData) {
        MetaAccount account = template.account();
        List<WhatsAppRegisterTemplateComponent> components = templateInputData.message().components();
        Optional<WhatsAppRegisterTemplateComponent> existingBodyComponent = components.stream()
                .filter(component -> WhatsAppRegisterComponentType.BODY.equals(component.getType()))
                .findFirst();
        if(existingBodyComponent.isEmpty()) {
            //if there is no body component - add empty one to fix possible issue
            WhatsAppRegisterTemplateComponent body = new WhatsAppRegisterTemplateBodyComponent();
            components.add(body);
        }

        return WhatsAppTemplateRegisterRequest.builder()
                .whatsAppBusinessAccountId(account.businessAccountId())
                .accessToken(account.accessToken())
                .templateRequest(templateInputData.message())
                .build();
    }

    @Override
    public Mono<UpdateTemplateResponse> update(WhatsAppTemplate template, WhatsAppTemplateUpdateData templateUpdate) {
        return client.updateTemplate(WhatsAppTemplateUpdateRequest.builder()
                .accessToken(template.account().accessToken())
                .whatsAppMessageTemplateId(template.whatsAppMessageTemplateId())
                .name(template.name())
                .updateRequest(templateUpdate.getMessage())
                .build());
    }

    @Override
    public Mono<DeleteTemplateResponse> delete(WhatsAppTemplate template) {
        if (template != null) {
            return client.deleteTemplate(buildDeleteRequest(template));
        }
        return Mono.empty();
    }

    private WhatsAppTemplateDeleteRequest buildDeleteRequest(WhatsAppTemplate template) {
        MetaAccount account = template.account();
        return WhatsAppTemplateDeleteRequest.builder()
                .accessToken(account.accessToken())
                .whatsAppBusinessAccountId(account.businessAccountId())
                .templateId(template.whatsAppMessageTemplateId())
                .templateName(template.name())
                .build();
    }
}
