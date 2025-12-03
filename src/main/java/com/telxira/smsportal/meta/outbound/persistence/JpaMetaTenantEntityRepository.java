package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.core.require.MetaTenantRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class JpaMetaTenantEntityRepository
        implements MetaTenantRepository {

    private final MetaTenantEntityRepository tenantRepository;

    @Override
    public List<MetaTenant> findAll() {
        return tenantRepository.findAll();
    }

    @Override
    public Optional<MetaTenant> findByExternalId(UUID externalId) {
        return tenantRepository.findByExternalId(externalId);
    }

    @Override
    public MetaTenant save(MetaTenant data) {
        return tenantRepository.save(data);
    }

    @Override
    public void deleteByExternalId(UUID externalId) {
        tenantRepository.deleteByExternalId(externalId);
    }

    @Override
    public boolean  existsByExternalId(UUID externalId) {
        return tenantRepository.existsByExternalId(externalId);
    }
}
