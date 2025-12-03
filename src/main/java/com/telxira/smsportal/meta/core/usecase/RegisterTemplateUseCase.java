package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.WhatsAppTemplate;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.expose.WhatsAppTemplateCreateData;
import com.telxira.smsportal.meta.expose.WhatsAppTemplateUpdateData;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppTemplateSimpleInfo;
import com.telxira.smsportal.meta.outbound.exception.TemplateException;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SendTemplateResponse;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.*;
import com.telxira.smsportal.meta.outbound.persistence.WhatsAppTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
public class RegisterTemplateUseCase {

    private final RegisterTemplateInWhatsAppUseCase registerTemplateInWhatsAppUseCase;
    private final WhatsAppTemplateRepository templateRepository;
    private final MetaAccountRepository accountRepository;

    public Flux<WhatsAppTemplateSimpleInfo> getAllTemplates(String businessAccountId) {
        return Mono.just(accountRepository.findByBusinessAccountId(businessAccountId))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(a -> {
                    if (a.isEmpty()) {
                        log.error("Cannot find account with given ID: {}", businessAccountId);
                        return Mono.empty();
                    }
                    return Mono.just(a.get());
                })
                .flatMapIterable(account1 -> templateRepository.findByAccountId(account1.id()))
                .map(template -> new WhatsAppTemplateSimpleInfo(template.name(), template.status(),
                        template.category().name(), template.whatsAppMessageTemplateId(), template.languageType()));
    }

    public Flux<WhatsAppTemplateSimpleInfo> importTemplates(String businessAccountId) {
        return Mono.just(accountRepository.findByBusinessAccountId(businessAccountId))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(account -> {
                    if (account.isEmpty()) {
                        log.error("Cannot find account with given ID: {}", businessAccountId);
                        return Mono.error(new IllegalArgumentException("Account not found"));
                    }
                    return Mono.just(account.get());
                })
                .flatMapMany(whatsAppAccount -> fetchAllTemplates(whatsAppAccount)
                        .map(template -> templateRepository
                                .findByNameAndWhatsAppMessageTemplateId(template.name(), template.id())
                                .orElseGet(() -> new WhatsAppTemplate()
                                        .externalId(UUID.randomUUID())
                                        .account(whatsAppAccount)
                                        .category(template.category())
                                        .name(template.name())
                                        .languageType(template.language())
                                        .whatsAppMessageTemplateId(template.id())
                                        .status(template.status()))
                                .updateCategory(template.category())
                                .updateStatus(template.status()))
                        .flatMap(this::saveTemplateWithRetry)
                        .onErrorContinue((throwable, obj) -> log.error("Error occurred during template synchronization", throwable))
                );
    }

    private Flux<TemplateResponse> fetchAllTemplates(MetaAccount account) {
        return fetchTemplatesPage(account, null)
                .expand(response -> {
                    if (response.data().isEmpty()) {
                        return Mono.empty();
                    }
                    log.info("Fetched page with {} templates. Next cursor: {}", response.data().size(),
                            response.paging() != null ? response.paging().cursors().after() : "none");
                    String nextPageCursor = response.paging() != null ? response.paging().cursors().after() : null;
                    if (nextPageCursor == null) {
                        return Mono.empty();
                    }
                    return fetchTemplatesPage(account, nextPageCursor);
                })
                .flatMapIterable(MessageTemplateResponse::data);
    }

    private Mono<MessageTemplateResponse> fetchTemplatesPage(MetaAccount account, String afterCursor) {
        return registerTemplateInWhatsAppUseCase.get(account, afterCursor)
                .switchIfEmpty(Mono.just(new MessageTemplateResponse(Collections.emptyList(), null)));
    }

    private Mono<WhatsAppTemplateSimpleInfo> saveTemplateWithRetry(WhatsAppTemplate template) {
        return Mono.fromCallable(() -> {
                    templateRepository.save(template);
                    log.info("Updated or added template with name: {}", template.name());
                    return new WhatsAppTemplateSimpleInfo(template.name(), template.status(),
                            template.category().name(), template.whatsAppMessageTemplateId(), template.languageType());
                })
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorResume(e -> {
                    log.error("Failed to save template: {} after retries", template.name(), e);
                    return Mono.error(() -> new TemplateException("Error during saveTemplate"));
                });
    }

    public Mono<TemplateResponse> getTemplateById(String businessAccountId, String templateId) {
        return Mono.just(accountRepository.findByBusinessAccountId(businessAccountId))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(a -> {
                    if (a.isEmpty()) {
                        log.error("Cannot find account with given ID: {}", businessAccountId);
                        return Mono.empty();
                    }
                    return Mono.just(a.get());
                })
                .flatMapMany(account -> fetchTemplatesUntilFound(account, null, templateId))
                .next();
    }

    private Flux<TemplateResponse> fetchTemplatesUntilFound(MetaAccount account,
                                                            String afterCursor, String templateId) {
        return fetchTemplatesPage(account, afterCursor)
                .flatMapMany(response -> {
                    List<TemplateResponse> filteredTemplates = response.data().stream()
                            .filter(template -> template.id().equals(templateId))
                            .collect(Collectors.toList());
                    if (!filteredTemplates.isEmpty()) {
                        return Flux.fromIterable(filteredTemplates);
                    } else {
                        String nextPageCursor = response.paging() != null ? response.paging().cursors().after() : null;
                        if (nextPageCursor != null) {
                            return fetchTemplatesUntilFound(account, nextPageCursor, templateId);
                        } else {
                            return Flux.empty();
                        }
                    }
                });
    }

    public Mono<WhatsAppTemplate> createTemplate(WhatsAppTemplateCreateData create) {
        return Mono.just(accountRepository.findByBusinessAccountId(create.businessAccountId()))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(a -> {
                    if (a.isEmpty()) {
                        log.error("Cannot find account with given ID: {}", create.businessAccountId());
                        return Mono.empty();
                    }
                    log.debug("Account with ID: {} found, proceeding with template creation.",
                            create.businessAccountId());
                    return Mono.just(a.get());
                })
                .mapNotNull(account -> {
                    log.debug("Creating WhatsApp template for account ID: {}", account.businessAccountId());
                    return new WhatsAppTemplate()
                            .externalId(UUID.randomUUID())
                            .account(account)
                            .category(create.message().category())
                            .name(create.message().name())
                            .languageType(create.message().language());
                })
                .flatMap(template -> {
                    log.info("Registering WhatsApp template named '{}' with WhatsApp service.", template.name());
                    return registerTemplateInWhatsAppUseCase.create(template, create)
                            .flatMap(send -> {
                                if (templateCategoryChanged(send)) {
                                    log.info("Template category changed to: {}", send.category());
                                    template.category(send.category());
                                }
                                template.whatsAppMessageTemplateId(send.id())
                                        .status(send.status());
                                log.debug("Saving WhatsApp template with name: {} for business account ID: {}",
                                        template.name(), template.businessAccountId());

                                return Mono.fromCallable(() -> templateRepository.save(template))
                                        .subscribeOn(Schedulers.boundedElastic());
                            });
                })
                .doOnSuccess(template -> log.info(
                        "Successfully created and saved WhatsApp template with name {} and business account ID: {}",
                        template.name(), template.businessAccountId()))
                .doOnError(e -> log.error("Failed to create WhatsApp template for externalAccountId: {}",
                        create.businessAccountId(), e));

    }

    private boolean templateCategoryChanged(SendTemplateResponse send) {
        return send != null && send.previousCategory() != null;
    }

    public Mono<UpdateTemplateResponse> updateTemplate(UUID templateExternalId,
                                                       WhatsAppTemplateUpdateData templateUpdate) {
        if (!templateExternalId.equals(templateUpdate.getTemplateId())) {
            log.error("TemplateExternalId doesn't match!");
            return Mono.error(new IllegalArgumentException("TemplateExternalId doesn't match!"));
        }
        return Mono.fromCallable(() -> templateRepository.findByExternalId(templateUpdate.getTemplateId()))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(foundTemplate -> {
                    if (foundTemplate.isPresent()) {
                        WhatsAppTemplate template = foundTemplate.get();
                        if (templateUpdate.getMessage().category() != null) {
                            template.category(templateUpdate.getMessage().category());
                        }
                        return registerTemplateInWhatsAppUseCase.update(template, templateUpdate)
                                .filter(UpdateTemplateResponse::success)
                                .flatMap(response -> {
                                    log.info("Template updated - response: {}", response.success());
                                    return Mono.fromCallable(() -> templateRepository.save(template))
                                            .subscribeOn(Schedulers.boundedElastic())
                                            .map(updated -> response);
                                });
                    } else {
                        return Mono.error(new IllegalArgumentException("Template not found"));
                    }
                });
    }

    public void saveStatus(WhatsAppTemplateStatusData status) {
        Optional<WhatsAppTemplate> whatsAppTemplate = templateRepository
                .findByNameAndAccountBusinessAccountId(status.messageTemplateName(), status.businessAccountId());
        if (whatsAppTemplate.isPresent()) {
            WhatsAppTemplate template = whatsAppTemplate.get();
            template.status(getTemplateStatusFromReason(status.reason()));
            templateRepository.save(template);
            log.info(String.format("Template of id %s is updated", template.id()));
        } else {
            log.error(String.format("Update of template %s and businessAccountId of %s failed. Template doesn't exist.",
                    status.messageTemplateName(), status.businessAccountId()));
        }
    }

    private String getTemplateStatusFromReason(WhatsAppReason reason) {
        return reason.getTemplateStatus().name();
    }

    public Mono<String> deleteTemplateById(String templateMessageId, String templateName) {
        return Mono.fromCallable(() -> templateRepository.findByNameAndWhatsAppMessageTemplateId(templateName, templateMessageId))
                .flatMap(optionalTemplate -> optionalTemplate.map(template -> registerTemplateInWhatsAppUseCase.delete(template)
                                .flatMap(deleteResponse -> {
                                    if (deleteResponse.success()) {
                                        return Mono.fromRunnable(() -> {
                                            templateRepository.delete(template);
                                            log.info("Template with ID {} deleted successfully.", templateMessageId);
                                        }).thenReturn(
                                                String.format("Template with ID %s deleted successfully.", templateMessageId)
                                        );
                                    } else {
                                        log.error("Failed to delete template with ID {} from Meta.", templateMessageId);
                                        return Mono.just(
                                                String.format("Failed to delete template with ID %s from Meta.", templateMessageId)
                                        );
                                    }
                                }))
                        .orElseGet(() -> Mono.just("Template not found.")));
    }
}
