package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MetaAccountEntityRepository
        extends JpaRepository<MetaAccount, Long> {

    Page<MetaAccount> findAllByTenant_ExternalId(UUID tenantExternalId, Pageable pageable);

    Page<MetaAccount> findAllByAppId(String appId, Pageable pageable);

    @Query("""
                select ma
                from MetaAccount ma
                where ma.appId = :appId
                  and ma.tenant.externalId in :tenantUuids
            """)
    Page<MetaAccount> findAllByAppIdAndCustomerIds(@Param("appId") String appId,
                                                   @Param("tenantUuids") List<UUID> tenantUuids,
                                                   Pageable pageable);

    List<MetaAccount> findAllByTenant_ExternalIdAndAppIdAndIsDisabledFalse(UUID tenantExternalId, String appId);

    List<MetaAccount> findAllByTenant_ExternalId(UUID tenantExternalId);

    Optional<MetaAccount> findByExternalId(UUID externalId);

    void deleteByBusinessAccountId(String businessAccountId);

    Optional<MetaAccount> findByBusinessAccountId(String businessAccountId);

    @Query("from MetaAccount a where a.isDisabled = false and a.tenant.externalId = :tenantExternalId")
    Optional<MetaAccount> findDefaultForTenant(UUID tenantExternalId);

    List<MetaAccount> findAllByWebhookVerifyToken(String webhookVerifyToken);
}
