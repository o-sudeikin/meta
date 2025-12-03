package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.expose.InvoiceDataRequest;
import com.telxira.smsportal.meta.expose.invoice.TenantForInvoiceCriteria;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class InvoiceUseCase {

    private final MetaAccountRepository metaAccountRepository;

    public Mono<List<String>> getAllTenantsWithAtLeastOneActiveAccount(TenantForInvoiceCriteria tenantForInvoiceCriteria){
        List<MetaAccount> tenantsWithActiveAccount = metaAccountRepository.findAll();
        return getActiveTenantUuidList(tenantsWithActiveAccount, tenantForInvoiceCriteria.getAppId(), tenantForInvoiceCriteria.getInstanceDateTo());
    }
    public boolean isTenantHasActiveAccount(UUID externalTenantId, InvoiceDataRequest tenantForInvoiceCriteria){
        List<MetaAccount> metaAccount = metaAccountRepository.findAllByTenant_ExternalIdAndAppIdAndIsDisabledFalse(externalTenantId, tenantForInvoiceCriteria.getAppId());
        return metaAccount
                .stream()
                .anyMatch(account -> isTenantActiveForInvoicePeriod(account, tenantForInvoiceCriteria.getInstanceTo()));
    }

    private Mono<List<String>> getActiveTenantUuidList(List<MetaAccount> accountList, String appId, Instant date){
        List<String> tenantsWithActiveAccount = accountList.stream()
                .filter(account -> account.createdAt().isBefore(date))
                .filter(account -> !account.isDisabled())
                .filter(account -> account.appId().equals(appId))
                .map(account -> account.tenant().getExternalId().toString())
                .distinct().toList();
        return Mono.justOrEmpty(tenantsWithActiveAccount);
    }

    boolean isTenantActiveForInvoicePeriod(MetaAccount metaAccount, Instant date) {
        Instant createdAt = metaAccount.tenant().getCreatedAt();
        return createdAt.isBefore(date);
    }
}