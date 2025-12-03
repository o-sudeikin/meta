package com.telxira.smsportal.embeddedsignup.usecase;

import com.telxira.smsportal.embeddedsignup.adapters.outbound.WhatsAppSignupClient;
import com.telxira.smsportal.embeddedsignup.dto.*;
import com.telxira.smsportal.embeddedsignup.exception.NotCompleteRegistrationException;
import com.telxira.smsportal.embeddedsignup.exception.WhatsappSignupException;
import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.core.usecase.tenancy.MetaAccountUseCase;
import com.telxira.smsportal.meta.core.usecase.tenancy.MetaTenantUseCase;
import com.telxira.smsportal.meta.expose.tenancy.*;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.MetaPhoneNumberService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import static com.telxira.smsportal.meta.expose.tenancy.MetaAccountStatus.ACTIVE;
import static com.telxira.smsportal.meta.expose.tenancy.MetaAccountStatus.IN_PROGRESS;

@Slf4j
@Service
@RequiredArgsConstructor
public class WhatsAppSignupCreateCustomerUseCase {

    @Value("${whatsapp.embedded.api.appSecret}")
    private String appSecret;

    @Value("${whatsapp.embedded.api.sysem-access-token}")
    private String adminAccessToken;

    @Value("${whatsapp.embedded.api.credit-line-id}")
    private String creditLineId;

    @Value("${whatsapp.embedded.api.admin-user-id}")
    private String adminUserId;

    @Value("${whatsapp.embedded.api.app-id}")
    private String metaAppId;

    private final WhatsAppSignupClient whatsAppSignupClient;
    private final MetaTenantUseCase tenantUseCase;
    private final MetaAccountUseCase accountUseCase;
    private final MetaPhoneNumberService phoneNumberService;

    public Mono<WhatsAppSignupResponse> process(WhatsAppSignupRequest request, UUID customerId) {
        return exchangeToken(request)
                .flatMap(tokenResponse -> processWithToken(request, customerId, tokenResponse.accessToken()))
                .flatMap(response ->
                        accountUseCase.updateStatus(request.wabaId(), ACTIVE)
                                .thenReturn(response)
                )
                .doOnSuccess(res -> log.info(
                        "Successfully processed WhatsApp signup for WABA={}, phoneNumber={}, customerId={}",
                        request.wabaId(), request.phoneNumberId(), customerId
                ))
                .doOnError(err -> log.error(
                        "WhatsApp signup process failed for metaAppId={}, code={}, customerId={}",
                        metaAppId, request.code(), customerId, err
                ))
                .onErrorMap(err -> {
                    if (err instanceof WhatsappSignupException) {
                        return err;
                    }
                    return new NotCompleteRegistrationException(
                            "Meta account has been created, but the embedded signup is still incomplete " + err.getMessage()
                    );
                });
    }

    private Mono<WhatsAppSignupResponse> processWithToken(WhatsAppSignupRequest request, UUID customerId, String token) {
        return Mono.zip(
                        ensureTenant(customerId),
                        fetchWaba(request, token)
                )
                .flatMap(tuple -> processAccountAndPhoneNumber(request, tuple.getT1(), tuple.getT2(), token));
    }

    private Mono<WhatsAppSignupResponse> processAccountAndPhoneNumber(WhatsAppSignupRequest request,
                                                                      MetaTenant tenant,
                                                                      WabaInfoResponse waba,
                                                                      String token) {
        return ensureOrUpdateAccount(request, waba, token, tenant)
                .flatMap(account -> processPhoneNumberRegistration(request, waba, account));
    }

    private Mono<WhatsAppSignupResponse> processPhoneNumberRegistration(
            WhatsAppSignupRequest request,
            WabaInfoResponse waba,
            MetaAccount account
    ) {
        return fetchPhoneNumber(request, account.accessToken())
                .flatMap(phone -> checkIfPhoneNumberExists(request.phoneNumberId())
                        .flatMap(exists -> {
                            if (exists) {
                                log.info("Phone number {} already exists, skipping registration", request.phoneNumberId());
                                if (account.isDisabled()) {
                                    throw new NotCompleteRegistrationException("Account is disabled");
                                }
                                return Mono.just(assembleResponse(waba, phone));
                            } else {
                                return createPhoneNumberData(phone, generate6DigitPin())
                                        .flatMap(phoneNumberData ->
                                                savePhoneNumberAndRegister(request, waba, phone, account, phoneNumberData)
                                        );
                            }
                        })
                );
    }

    private Mono<Boolean> checkIfPhoneNumberExists(String phoneNumberId) {
        return phoneNumberService.findByPhoneNumberId(phoneNumberId)
                .onErrorReturn(false);
    }

    private Mono<WhatsAppSignupResponse> savePhoneNumberAndRegister(WhatsAppSignupRequest request,
                                                                    WabaInfoResponse waba,
                                                                    PhoneNumberResponse phone,
                                                                    MetaAccount account,
                                                                    MetaPhoneNumberData phoneNumberData) {
        return phoneNumberService.handlePhoneNumbersOnUpdate(
                        request.wabaId(),
                        new MetaAccountUpdateInputData(
                                waba.name(),
                                request.appId(),
                                account.accessToken(),
                                List.of(phoneNumberData)
                        )
                )
                .then(registerPhoneNumber(phone, account.accessToken(), phoneNumberData.pin()))
                .thenReturn(assembleResponse(waba, phone));
    }

    private Mono<ExchangeTokenResponse> exchangeToken(WhatsAppSignupRequest request) {
        return whatsAppSignupClient.exchangeAuthCode(metaAppId, appSecret, request.code())
                .doOnSuccess(token ->
                        log.info("Token exchange successful for code={}", request.code()))
                .doOnError(err ->
                        log.error("Token exchange failed for code={}", request.code(), err))
                .onErrorMap(err ->
                        new WhatsappSignupException("Failed to fetch WABA info for wabaId=" + request.wabaId()));
    }

    private Mono<MetaTenant> ensureTenant(UUID customerId) {
        return tenantUseCase.getByExternalId(customerId)
                .switchIfEmpty(tenantUseCase.create(new MetaTenantDto(customerId, Instant.now(), Instant.now())));
    }

    private Mono<MetaAccount> ensureOrUpdateAccount(WhatsAppSignupRequest request,
                                                    WabaInfoResponse waba, String token,
                                                    MetaTenant tenant) {
        return accountUseCase.getByBusinessId(request.wabaId())
                .flatMap(existing -> accountUseCase.updateToken(waba.id(), token)
                        .thenReturn(existing))
                .switchIfEmpty(createNewAccount(request, waba, token, tenant));
    }

    private Mono<Void> registerPhoneNumber(PhoneNumberResponse phone, String accessToken, String pin) {
        RegisterPhoneRequest body = new RegisterPhoneRequest("whatsapp", pin);

        return whatsAppSignupClient.registerPhoneNumber(phone.id(), formatBearerToken(accessToken), body)
                .doOnSuccess(unused -> log.info("Successfully registered phone number {} with PIN={}", phone.id(), pin))
                .doOnError(err -> log.error("Failed to register phone number {}", phone.id(), err))
                .onErrorMap(err -> new NotCompleteRegistrationException(
                        "Failed to register phone number for phoneId=" + phone.id()))
                .then();
    }

    private Mono<WabaInfoResponse> fetchWaba(WhatsAppSignupRequest request, String accessToken) {
        return whatsAppSignupClient.getWaba(request.wabaId(), formatBearerToken(accessToken))
                .doOnSuccess(waba -> log.info("Successfully fetched WABA info for wabaId={}", request.wabaId()))
                .doOnError(err -> log.error("Failed to fetch WABA info for wabaId={}", request.wabaId(), err))
                .onErrorMap(err -> new WhatsappSignupException("Failed to fetch WABA info for wabaId=" + request.wabaId()));
    }

    private Mono<PhoneNumberResponse> fetchPhoneNumber(WhatsAppSignupRequest request, String accessToken) {
        return whatsAppSignupClient.getPhoneNumber(request.phoneNumberId(), formatBearerToken(accessToken))
                .doOnSuccess(phone -> log.info("Successfully fetched phone number info for phoneId={}", request.phoneNumberId()))
                .doOnError(err -> log.error("Failed to fetch phone number info for phoneId={}", request.phoneNumberId(), err))
                .onErrorMap(err -> new NotCompleteRegistrationException("Failed to fetch phone number for phoneId=" + request.phoneNumberId()));
    }

    private Mono<String> subscribeToWebhooks(String wabaId, String accessToken) {
        return whatsAppSignupClient.subscribeApp(wabaId, formatBearerToken(accessToken))
                .doOnSuccess(response -> log.info("Successfully subscribed to webhooks for WABA {}: {}", wabaId, response))
                .doOnError(error -> log.error("Failed to subscribe to webhooks for WABA {}: {}", wabaId, error.getMessage()));
    }

    private Mono<String> assignUserAndShareCreditLine(String wabaId) {
        return whatsAppSignupClient.assignUserToWaba(
                        wabaId,
                        formatBearerToken(adminAccessToken),
                        new AssignUserRequest(adminUserId, List.of("MANAGE")))
                .then(whatsAppSignupClient.shareCreditLine(creditLineId, "EUR", wabaId, formatBearerToken(adminAccessToken)))
                .flatMap(response ->
                        accountUseCase.setSharedCreditLine(wabaId, true)
                                .thenReturn(response)
                )
                .doOnSuccess(response -> log.info("Successfully shared credit line WABA {}: {}", wabaId, response))
                .doOnError(error -> log.error("Failed to share credit line for WABA {}: {}", wabaId, error.getMessage()))
                .onErrorMap(err -> new NotCompleteRegistrationException("Failed to share credit line"));
    }

    private String formatBearerToken(String accessToken) {
        return "Bearer " + accessToken;
    }

    private WhatsAppSignupResponse assembleResponse(WabaInfoResponse waba, PhoneNumberResponse phone) {
        return new WhatsAppSignupResponse(waba.name(), waba.id(), phone.displayPhoneNumber(), phone.id());
    }

    private String generate6DigitPin() {
        int pin = 100000 + new Random().nextInt(900000);
        return String.valueOf(pin);
    }

    private Mono<MetaAccount> createNewAccount(WhatsAppSignupRequest request, WabaInfoResponse waba, String token, MetaTenant tenant) {
        MetaAccountInputData accountData = new MetaAccountInputData(
                tenant.getExternalId(),
                ChannelType.WHATSAPP,
                waba.name(),
                request.wabaId(),
                token,
                UUID.randomUUID().toString(),
                request.appId(),
                metaAppId,
                List.of(),
                IN_PROGRESS,
                true,
                false
        );

        return accountUseCase.create(accountData)
                .flatMap(account ->
                        subscribeToWebhooks(waba.id(), token)
                                .then(assignUserAndShareCreditLine(waba.id()))
                                .thenReturn(account)
                );
    }

    private Mono<MetaPhoneNumberData> createPhoneNumberData(PhoneNumberResponse phone, String pin) {
        return Mono.fromCallable(() ->
                new MetaPhoneNumberData(
                        phone.verifiedName(),
                        phone.displayPhoneNumber(),
                        phone.id(),
                        true,
                        null,
                        pin
                )
        );
    }
}
