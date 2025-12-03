package com.telxira.smsportal.common.security;

import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class MetaAccountSecurityValidator implements SecurityValidator {

    private final MetaAccountRepository metaAccountRepository;

    @Override
    public Mono<Boolean> isAuthorizedForBusinessAccountUser(AuthenticatedUserClaims userClaims, String businessAccountId) {
        return Mono.fromCallable(() -> metaAccountRepository.findByBusinessAccountId(businessAccountId)
                        .orElseThrow(() -> new AccessDeniedException("Access denied")))
                .flatMap(metaAccount -> {
                    if (metaAccount.tenant().getExternalId().toString().equals(userClaims.customerUUID())) {
                        return Mono.just(true);
                    }
                    return Mono.error(new AccessDeniedException("Access denied"));
                });
    }

}