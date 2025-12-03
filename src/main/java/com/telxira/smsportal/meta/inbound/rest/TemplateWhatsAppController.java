package com.telxira.smsportal.meta.inbound.rest;


import com.telxira.smsportal.meta.core.usecase.RegisterTemplateUseCase;
import com.telxira.smsportal.meta.expose.WhatsAppTemplateCreateData;
import com.telxira.smsportal.meta.expose.WhatsAppTemplateUpdateData;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppTemplateSimpleInfo;
import com.telxira.smsportal.meta.inbound.rest.model.TemplateCreatedResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.UpdateTemplateResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
class TemplateWhatsAppController {
    private final RegisterTemplateUseCase templateService;

    @GetMapping("/api/accounts/{businessAccountId}/templates")
    public Flux<WhatsAppTemplateSimpleInfo> getAllTemplates(@PathVariable String businessAccountId) {
        return templateService.getAllTemplates(businessAccountId);
    }

    @PostMapping("/api/templates")
    public Mono<TemplateCreatedResponse> createTemplate(@RequestBody @Valid WhatsAppTemplateCreateData templateInputData) {
        return templateService.createTemplate(templateInputData)
                .map(whatsappTemplate -> new TemplateCreatedResponse(
                        whatsappTemplate.externalId(),
                        whatsappTemplate.name(),
                        whatsappTemplate.whatsAppMessageTemplateId(),
                        whatsappTemplate.languageType(),
                        whatsappTemplate.category(),
                        whatsappTemplate.status()));
    }

    @PutMapping("/api/templates/{templateExternalId}")
    public Mono<UpdateTemplateResponse> updateTemplate(@PathVariable UUID templateExternalId, @RequestBody WhatsAppTemplateUpdateData templateDataToUpdate) {
        return templateService.updateTemplate(templateExternalId, templateDataToUpdate);
    }

}
