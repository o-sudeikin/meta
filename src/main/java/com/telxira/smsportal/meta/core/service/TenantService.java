package com.telxira.smsportal.meta.core.service;

import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.core.require.MetaTenantRepository;
import com.telxira.smsportal.meta.outbound.exception.MetaNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final MetaTenantRepository tenantRepository;

    public MetaTenant getByExternalId(UUID externalId) {
        return tenantRepository.findByExternalId(externalId)
                .orElseThrow(() -> new MetaNotFoundException(MetaTenant.class.toString(), externalId.toString()));
    }

    public Optional<MetaTenant> findByExternalId(UUID externalId) {
        return tenantRepository.findByExternalId(externalId);
    }
}
