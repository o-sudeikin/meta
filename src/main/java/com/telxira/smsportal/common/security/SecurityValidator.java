package com.telxira.smsportal.common.security;

import reactor.core.publisher.Mono;

public interface SecurityValidator {

    Mono<Boolean> isAuthorizedForBusinessAccountUser(AuthenticatedUserClaims userClaims, String businessAccountId);

    default Mono<Boolean> isAdminOrAuthorizedForBusinessAccountUser(AuthenticatedUserClaims userClaims,
                                                                    String businessAccountId) {
        return userClaims.isAdmin() ? Mono.just(true)
                : isAuthorizedForBusinessAccountUser(userClaims, businessAccountId);
    }

}