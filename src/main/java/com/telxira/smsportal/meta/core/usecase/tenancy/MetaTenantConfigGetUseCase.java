package com.telxira.smsportal.meta.core.usecase.tenancy;

import com.telxira.smsportal.meta.core.model.FeatureFlag;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.expose.tenancy.MetaTenantConfigDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MetaTenantConfigGetUseCase {
    private final MetaAccountRepository accountRepository;

    public MetaTenantConfigDto getByTenantExternalId(UUID tenantExternalId) {
        return new MetaTenantConfigDto(createFeatureFlagMap(tenantExternalId));
    }

    private EnumMap<FeatureFlag, Boolean> createFeatureFlagMap(UUID tenantExternalId) {
        final var hasAnyActiveAccount = accountRepository.findAllByTenantExternalId(tenantExternalId)
                .stream()
                .anyMatch(account -> !account.isDisabled());

        var featureFlags = new EnumMap<FeatureFlag, Boolean>(FeatureFlag.class);
        featureFlags.put(FeatureFlag.ACTIVE, hasAnyActiveAccount);
        featureFlags.put(FeatureFlag.ONE_TO_ONE, hasAnyActiveAccount);
        featureFlags.put(FeatureFlag.CAMPAIGN, hasAnyActiveAccount);
        return featureFlags;
    }
}
