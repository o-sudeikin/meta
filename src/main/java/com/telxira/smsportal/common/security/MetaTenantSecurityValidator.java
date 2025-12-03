package com.telxira.smsportal.common.security;

import com.telxira.smsportal.meta.core.require.MetaTenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MetaTenantSecurityValidator implements SecurityValidator {

    private final MetaTenantRepository metaTenantRepository;

    @Override
    public Mono<Boolean> isAuthorizedForBusinessAccountUser(AuthenticatedUserClaims userClaims, String tenantId) {
        return Mono.fromCallable(() -> metaTenantRepository.findByExternalId(UUID.fromString(tenantId))
                        .orElseThrow(() -> new AccessDeniedException("Access denied")))
                .flatMap(metaTenant -> {
                    if (metaTenant.getExternalId().toString().equals(userClaims.customerUUID())) {
                        return Mono.just(true);
                    }
                    return Mono.error(new AccessDeniedException("Access denied"));
                });
    }

}
