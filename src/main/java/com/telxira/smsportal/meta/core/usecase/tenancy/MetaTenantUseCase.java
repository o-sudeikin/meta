package com.telxira.smsportal.meta.core.usecase.tenancy;

import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.core.require.MetaTenantRepository;
import com.telxira.smsportal.meta.expose.tenancy.MetaTenantDto;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RequiredArgsConstructor
public class MetaTenantUseCase {

    private final MetaTenantRepository tenantRepository;

    public Mono<MetaTenant> getByExternalId(UUID externalId) {
        return Mono.justOrEmpty(tenantRepository.findByExternalId(externalId));
    }

    public Mono<MetaTenant> create(MetaTenantDto input) {
        return Mono.just(new MetaTenant()
                        .setExternalId(input.customerUuid()))
                .map(tenantRepository::save);
    }

    @Transactional
    public void deleteByExternalId(UUID externalId) {
        tenantRepository.deleteByExternalId(externalId);
    }

}
