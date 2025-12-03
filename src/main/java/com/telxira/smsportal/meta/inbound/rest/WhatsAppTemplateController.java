package com.telxira.smsportal.meta.inbound.rest;


import com.telxira.smsportal.meta.core.usecase.RegisterTemplateUseCase;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppTemplateSimpleInfo;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.TemplateResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
class WhatsAppTemplateController {
    private final RegisterTemplateUseCase templateService;

    @GetMapping("/api/whatsapp/accounts/{businessAccountId}/templates/synchronization")
    public Flux<WhatsAppTemplateSimpleInfo> synchronizationTemplatesForAccount(@PathVariable String businessAccountId) {
        return templateService.importTemplates(businessAccountId);
    }


    @GetMapping("/api/whatsapp/accounts/{businessAccountId}/templates/{templateId}")
    public Mono<TemplateResponse> getTemplateByIdForAccount(@PathVariable String businessAccountId, @PathVariable String templateId) {
        return templateService.getTemplateById(businessAccountId, templateId);
    }

    @DeleteMapping("/api/templates/{templateMessageId}/name/{templateName}")
    public Mono<String> deleteTemplate(@PathVariable String templateMessageId, @PathVariable String templateName) {
        return templateService.deleteTemplateById(templateMessageId, templateName);
    }


}
