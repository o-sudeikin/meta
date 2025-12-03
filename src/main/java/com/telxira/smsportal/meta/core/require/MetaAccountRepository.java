package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public interface MetaAccountRepository {

    List<MetaAccount> findAllByTenant_ExternalIdAndAppIdAndIsDisabledFalse(UUID tenantId, String appId);

    Optional<MetaAccount> findDefaultForTenant(UUID tenantExternalId);

    Page<MetaAccount> findAllByTenantExternalId(UUID tenantExternalId, Pageable pageable);

    List<MetaAccount> findAllByTenantExternalId(UUID tenantExternalId);

    Page<MetaAccount> findAllByAppId(String appId, Pageable pageable);

    Page<MetaAccount> findAllByAppIdForCustomers(String appId, List<UUID> customerIds, Pageable pageable);

    List<MetaAccount> findAll();

    MetaAccount save(MetaAccount account);

    void deleteByBusinessAccountId(String businessAccountId);

    Optional<MetaAccount> findByBusinessAccountId(String businessAccountId);
}
