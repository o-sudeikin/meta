package com.telxira.smsportal.meta.core.usecase.tenancy;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.require.MetaTenantRepository;
import com.telxira.smsportal.meta.core.usecase.ResellerUseCase;
import com.telxira.smsportal.meta.core.vo.ResellerCustomerInfo;
import com.telxira.smsportal.meta.expose.tenancy.*;
import com.telxira.smsportal.meta.outbound.exception.MetaNotFoundException;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.MetaPhoneNumberMapper;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.MetaPhoneNumberService;
import com.telxira.smsportal.meta.outbound.persistence.MetaPhoneNumberEntityRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.util.*;

import static com.telxira.smsportal.meta.expose.tenancy.MetaAccountStatus.ACTIVE;

@AllArgsConstructor
@Component
public class MetaAccountUseCase {

    private final MetaAccountRepository accountRepository;
    private final MetaTenantRepository tenantRepository;
    private final MetaPhoneNumberService metaPhoneNumberService;
    private final MetaPhoneNumberEntityRepository phoneNumberRepository;
    private final MetaPhoneNumberMapper metaPhoneNumberMapper;
    private final ResellerUseCase resellerUseCase;

    public Mono<List<MetaPhoneNumberDto>> getActivePhoneNumbers(String businessAccountId) {
        return Mono.justOrEmpty(phoneNumberRepository.findAllByAccount_businessAccountId(businessAccountId))
                .map(phoneNumbers -> phoneNumbers.stream()
                        .filter(MetaPhoneNumber::isActive)
                        .map(metaPhoneNumberMapper::mapToDto)
                        .toList()
                );
    }

    public Mono<MetaAccountDto> getByBusinessAccountId(String businessAccountId) {
        return Mono.justOrEmpty(accountRepository.findByBusinessAccountId(businessAccountId))
                .map(account -> {
                    List<MetaPhoneNumberDto> phoneNumbers = metaPhoneNumberService.getPhoneNumbersForAccount(account);
                    return MetaAccountDto.fromWithPhoneNumber(account, phoneNumbers);
                });
    }

    public Mono<MetaAccount> getDefaultForTenant(UUID tenantExternalId) {
        Optional<MetaAccount> maybeMetaAccount = accountRepository.findDefaultForTenant(tenantExternalId);
        return Mono.justOrEmpty(maybeMetaAccount);
    }

    public Mono<MetaAccount> getByBusinessId(String id) {
        Optional<MetaAccount> maybeMetaAccount = accountRepository.findByBusinessAccountId(id);
        return Mono.justOrEmpty(maybeMetaAccount);
    }

    public Mono<Page<MetaAccountUserDto>> listAllByTenantExternalId(UUID tenantExternalId, Pageable pageable) {
        return Mono.fromSupplier(() -> {
            Page<MetaAccount> page = accountRepository.findAllByTenantExternalId(tenantExternalId, pageable);

            List<MetaAccountUserDto> result = page.getContent().stream()
                    .map(account -> {
                        List<MetaPhoneNumberDto> phones = phoneNumberRepository.findAllByAccount(account)
                                .stream()
                                .map(metaPhoneNumberMapper::mapToDto)
                                .toList();
                        return MetaAccountUserDto.fromWithPhoneNumbers(account, phones);
                    })
                    .toList();

            return new PageImpl<>(result, pageable, page.getTotalElements());
        });
    }

    public Mono<Page<MetaAccount>> listAll(String appId, UUID customerUuid, Pageable pageable) {
        ResellerCustomerInfo resellerInfo = resellerUseCase.getResellerInfo(customerUuid);
        if (!resellerInfo.isReseller()) {
            return Mono.just(accountRepository.findAllByAppId(appId, pageable));
        } else {
            return Mono.justOrEmpty(accountRepository.findAllByAppIdForCustomers(appId, resellerInfo.customerIds(), pageable));
        }
    }

    @Transactional
    public Mono<MetaAccount> create(MetaAccountInputData input) {
        return Mono.justOrEmpty(tenantRepository.findByExternalId(input.tenantId())
                        .or(() -> Optional.of(createTenant(input.tenantId()))))
                .flatMap(metaTenant -> {
                    MetaAccount metaAccount = new MetaAccount()
                            .externalId(UUID.randomUUID())
                            .tenant(metaTenant)
                            .channel(input.channel())
                            .name(input.name())
                            .businessAccountId(input.businessAccountId())
                            .accessToken(input.accessToken())
                            .webhookVerifyToken(input.webhookVerifyToken())
                            .metaAppId(input.metaAppId())
                            .appId(input.appId())
                            .status(input.status())
                            .isDisabled(input.isDisabled() != null ? input.isDisabled() : false)
                            .isCreditLineShared(input.isCreditLineShared() != null ? input.isCreditLineShared() : false);
                    return Mono.just(accountRepository.save(metaAccount));
                })
                .flatMap(account -> metaPhoneNumberService.handlePhoneNumbersOnCreate(account, input)
                        .thenReturn(account))
                .switchIfEmpty(Mono.error(new MetaNotFoundException(MetaTenant.class.toString(), input.tenantId().toString())));
    }

    @Transactional
    public Mono<MetaAccount> update(String businessAccountId, MetaAccountUpdateInputData input) {
        return Mono.justOrEmpty(accountRepository.findByBusinessAccountId(businessAccountId))
                .map(account -> {
                    account.name(input.name())
                            .metaAppId(input.metaAppId());
                    return accountRepository.save(account);
                })
                .flatMap(account -> metaPhoneNumberService.handlePhoneNumbersOnUpdate(businessAccountId, input)
                        .thenReturn(account))
                .switchIfEmpty(Mono.error(new MetaNotFoundException(MetaAccount.class.toString(), businessAccountId)));
    }

    @Transactional
    public void deleteByBusinessAccountId(String businessAccountId) {
        accountRepository.deleteByBusinessAccountId(businessAccountId);
    }

    @Transactional
    public Mono<MetaAccount> updateStatus(String accountId, MetaAccountStatus newStatus) {
        return Mono.justOrEmpty(accountRepository.findByBusinessAccountId(accountId))
                .flatMap(account -> {
                    account.status(newStatus);
                    if (ACTIVE.equals(newStatus)) {
                        account.isDisabled(false);
                    }
                    return Mono.fromCallable(() -> accountRepository.save(account));
                });
    }

    @Transactional
    public Mono<MetaAccount> updateToken(String accountId, String token) {
        return Mono.justOrEmpty(accountRepository.findByBusinessAccountId(accountId))
                .flatMap(account -> {
                    account.accessToken(token);
                    return Mono.fromCallable(() -> accountRepository.save(account));
                });
    }

    @Transactional
    public Mono<MetaAccount> setSharedCreditLine(String accountId, Boolean sharedCreditLine) {
        return Mono.justOrEmpty(accountRepository.findByBusinessAccountId(accountId))
                .flatMap(account -> {
                    account.isCreditLineShared(sharedCreditLine);
                    return Mono.fromCallable(() -> accountRepository.save(account));
                });
    }

    private MetaTenant createTenant(UUID tenantId) {
        MetaTenant input = new MetaTenant();
        input.setExternalId(tenantId);
        return tenantRepository.save(input);
    }
}
