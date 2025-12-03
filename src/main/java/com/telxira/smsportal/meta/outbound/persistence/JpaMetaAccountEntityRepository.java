package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class JpaMetaAccountEntityRepository
        implements MetaAccountRepository {

    private final MetaAccountEntityRepository repository;

    @Override
    public Optional<MetaAccount> findDefaultForTenant(UUID tenantExternalId) {
        return repository.findDefaultForTenant(tenantExternalId);
    }

    @Override
    public Page<MetaAccount> findAllByTenantExternalId(UUID tenantExternalId, Pageable pageable) {
        return repository.findAllByTenant_ExternalId(tenantExternalId, pageable);
    }

    @Override
    public List<MetaAccount> findAllByTenantExternalId(UUID tenantExternalId) {
        return repository.findAllByTenant_ExternalId(tenantExternalId);
    }

    @Override
    public Page<MetaAccount> findAllByAppId(String appId, Pageable pageable) {
        return repository.findAllByAppId(appId, pageable);
    }

    @Override
    public Page<MetaAccount> findAllByAppIdForCustomers(String appId, List<UUID> customerIds, Pageable pageable) {
        return repository.findAllByAppIdAndCustomerIds(appId, customerIds, pageable);
    }

    @Override
    public List<MetaAccount> findAll() {
        return repository.findAll();
    }

    @Override
    public MetaAccount save(MetaAccount account) {
        return repository.save(account);
    }

    public void deleteByBusinessAccountId(String businessAccountId) {
        repository.deleteByBusinessAccountId(businessAccountId);
    }

    @Override
    public Optional<MetaAccount> findByBusinessAccountId(String businessAccountId) {
        return repository.findByBusinessAccountId(businessAccountId);
    }

    @Override
    public List<MetaAccount> findAllByTenant_ExternalIdAndAppIdAndIsDisabledFalse(UUID tenantId, String appId) {
        return repository.findAllByTenant_ExternalIdAndAppIdAndIsDisabledFalse(tenantId, appId);
    }
}
