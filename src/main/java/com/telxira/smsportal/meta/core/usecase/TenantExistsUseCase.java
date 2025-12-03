package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.require.MetaTenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantExistsUseCase {

    private final MetaTenantRepository tenantRepository;

    public void checkTenantCanBeProceed (UUID externalId) {
        if (!tenantRepository.existsByExternalId(externalId)){
            throw new IllegalStateException();
        }
    }
}
